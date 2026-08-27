package api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.javalin.Javalin;

/**
 * Testes de integração da API: sobem o servidor de verdade, numa porta
 * aleatória e sobre um banco temporário.
 *
 * A ordem importa porque o estado é o banco: o usuário criado no primeiro
 * teste é a credencial dos seguintes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PaperflyApiTest {

  private static Javalin app;
  private static Path databaseDirectory;
  private static String baseUrl;
  private static String token;

  private static final HttpClient CLIENT = HttpClient.newHttpClient();

  @BeforeAll
  static void subirServidor() throws IOException {
    // Antes de qualquer classe de infra carregar: o CompanyFacade é Singleton
    // e lê o banco ao ser construído.
    databaseDirectory = Files.createTempDirectory("paperfly-api-test");
    System.setProperty("paperfly.database", databaseDirectory.resolve("test.db").toString());

    app = new PaperflyApi().start(0);
    baseUrl = "http://localhost:" + app.port();
  }

  @AfterAll
  static void derrubarServidor() {
    if (app != null) {
      app.stop();
    }
    System.clearProperty("paperfly.database");
  }

  private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
    return CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
  }

  private HttpRequest.Builder json(String path) {
    return HttpRequest.newBuilder(URI.create(baseUrl + path)).header("Content-Type", "application/json");
  }

  private HttpRequest.Builder authorized(String path) {
    return json(path).header("Authorization", "Bearer " + token);
  }

  @Test
  @Order(1)
  @DisplayName("health responde sem autenticação")
  void healthEhPublico() throws Exception {
    HttpResponse<String> response = send(json("/api/health").GET());

    assertEquals(200, response.statusCode());
    assertTrue(response.body().contains("\"ok\""));
  }

  @Test
  @Order(2)
  @DisplayName("com a base vazia, o bootstrap libera sem token")
  void bootstrapLiberaBaseVazia() throws Exception {
    assertEquals(200, send(json("/api/users").GET()).statusCode());
  }

  @Test
  @Order(4)
  @DisplayName("primeiro usuário é criado pelo bootstrap e autentica")
  void criaUsuarioEAutentica() throws Exception {
    // Base vazia: o bootstrap libera o cadastro inicial sem token, igual ao
    // console. Depois deste POST a API passa a exigir autenticação, o que os
    // testes seguintes verificam.
    HttpResponse<String> criado = send(json("/api/users")
      .POST(HttpRequest.BodyPublishers.ofString(
        "{\"login\":\"ana\",\"password\":\"abc12345\",\"day\":1,\"month\":2,\"year\":1990}")));

    assertEquals(201, criado.statusCode());
    assertFalse(criado.body().contains("password"), "a resposta não pode conter senha nem hash");

    HttpResponse<String> autenticado = send(json("/api/login")
      .POST(HttpRequest.BodyPublishers.ofString(
        "{\"login\":\"ana\",\"password\":\"abc12345\"}")));

    assertEquals(200, autenticado.statusCode());
    token = autenticado.body().replaceAll(".*\"token\"\\s*:\\s*\"([^\"]+)\".*", "$1");
    assertFalse(token.isBlank());
  }

  @Test
  @Order(5)
  @DisplayName("com usuário cadastrado, rota protegida sem token responde 401")
  void exigeAutenticacaoDepoisDoBootstrap() throws Exception {
    assertEquals(401, send(json("/api/users").GET()).statusCode());
    assertEquals(401, send(json("/api/employees").GET()).statusCode());
    assertEquals(401, send(
      json("/api/users").header("Authorization", "Bearer nao-e-um-token").GET()).statusCode());
  }

  @Test
  @Order(6)
  @DisplayName("senha errada responde 401 sem revelar se o login existe")
  void rejeitaSenhaErrada() throws Exception {
    HttpResponse<String> existente = send(json("/api/login")
      .POST(HttpRequest.BodyPublishers.ofString("{\"login\":\"ana\",\"password\":\"errada12\"}")));
    HttpResponse<String> inexistente = send(json("/api/login")
      .POST(HttpRequest.BodyPublishers.ofString("{\"login\":\"zzz\",\"password\":\"errada12\"}")));

    assertEquals(401, existente.statusCode());
    assertEquals(401, inexistente.statusCode());
    assertEquals(existente.body(), inexistente.body());
  }

  @Test
  @Order(7)
  @DisplayName("validação de login e senha vem de HandleUserValidation")
  void validaEntrada() throws Exception {
    HttpResponse<String> loginComDigito = send(authorized("/api/users")
      .POST(HttpRequest.BodyPublishers.ofString(
        "{\"login\":\"bob1\",\"password\":\"senha1234\",\"day\":1,\"month\":2,\"year\":1990}")));
    HttpResponse<String> senhaCurta = send(authorized("/api/users")
      .POST(HttpRequest.BodyPublishers.ofString(
        "{\"login\":\"bob\",\"password\":\"123\",\"day\":1,\"month\":2,\"year\":1990}")));
    HttpResponse<String> dataInvalida = send(authorized("/api/users")
      .POST(HttpRequest.BodyPublishers.ofString(
        "{\"login\":\"bob\",\"password\":\"senha1234\",\"day\":31,\"month\":2,\"year\":1990}")));

    assertEquals(400, loginComDigito.statusCode());
    assertEquals(400, senhaCurta.statusCode());
    assertEquals(400, dataInvalida.statusCode());
  }

  @Test
  @Order(8)
  @DisplayName("login repetido responde 409")
  void rejeitaLoginDuplicado() throws Exception {
    HttpResponse<String> response = send(authorized("/api/users")
      .POST(HttpRequest.BodyPublishers.ofString(
        "{\"login\":\"ana\",\"password\":\"abc12345\",\"day\":1,\"month\":2,\"year\":1990}")));

    assertEquals(409, response.statusCode());
  }

  @Test
  @Order(9)
  @DisplayName("as duas estratégias de bônus são escolhidas pelo sinal do banco de horas")
  void aplicaEstrategiaDeBonus() throws Exception {
    HttpResponse<String> criado = send(authorized("/api/employees")
      .POST(HttpRequest.BodyPublishers.ofString(
        "{\"fullname\":\"Maria Silva\",\"password\":\"senha1234\",\"address\":\"Rua A\","
        + "\"email\":\"m@x.com\",\"phone\":\"1111-2222\",\"day\":15,\"month\":3,\"year\":1985,"
        + "\"kindVacation\":\"Unificadas\"}")));
    assertEquals(201, criado.statusCode());

    String id = criado.body().replaceAll(".*\"employeeId\"\\s*:\\s*\"([^\"]+)\".*", "$1");

    assertEquals(201, send(authorized("/api/employees/" + id + "/salaries")
      .POST(HttpRequest.BodyPublishers.ofString("{\"price\":5000,\"yearsOfWork\":1}"))).statusCode());

    HttpResponse<String> extra = send(authorized("/api/employees/" + id)
      .PUT(HttpRequest.BodyPublishers.ofString("{\"bankOfHours\":10}")));
    assertTrue(extra.body().contains("CalculateBonusIncrease"), extra.body());
    assertTrue(extra.body().contains("5500.0"), extra.body());

    HttpResponse<String> devidas = send(authorized("/api/employees/" + id)
      .PUT(HttpRequest.BodyPublishers.ofString("{\"bankOfHours\":-10}")));
    assertTrue(devidas.body().contains("CalculateBonusDecrease"), devidas.body());
  }

  @Test
  @Order(10)
  @DisplayName("férias passam pelo Builder e recusam tipo desconhecido")
  void defineFerias() throws Exception {
    String id = send(authorized("/api/employees").GET()).body()
      .replaceAll(".*?\"employeeId\"\\s*:\\s*\"([^\"]+)\".*", "$1");

    HttpResponse<String> valido = send(authorized("/api/employees/" + id + "/vacation")
      .PUT(HttpRequest.BodyPublishers.ofString("{\"kindVacation\":\"Divididas\"}")));
    HttpResponse<String> invalido = send(authorized("/api/employees/" + id + "/vacation")
      .PUT(HttpRequest.BodyPublishers.ofString("{\"kindVacation\":\"Trimestrais\"}")));

    assertEquals(200, valido.statusCode());
    assertTrue(valido.body().contains("Divididas"));
    assertEquals(400, invalido.statusCode());
  }

  @Test
  @Order(11)
  @DisplayName("empregado inexistente responde 404")
  void empregadoInexistente() throws Exception {
    assertEquals(404, send(authorized("/api/employees/NAO-EXISTE").GET()).statusCode());
  }

  @Test
  @Order(12)
  @DisplayName("logout invalida o token")
  void logoutInvalidaToken() throws Exception {
    assertEquals(204, send(authorized("/api/logout")
      .POST(HttpRequest.BodyPublishers.noBody())).statusCode());
    assertEquals(401, send(authorized("/api/users").GET()).statusCode());
  }
}
