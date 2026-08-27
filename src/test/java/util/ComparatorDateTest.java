package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import business.model.Date;
import business.model.User;

class ComparatorDateTest {

  private final Comparator<User> comparator = new ComparatorDate();

  private User user(String login, int day, int month, int year) {
    return new User("Unificadas", login, "senha1234", new Date(day, month, year));
  }

  private List<String> loginsEmOrdem(User... users) {
    TreeSet<User> ordered = new TreeSet<User>(comparator);
    for (User user : users) {
      ordered.add(user);
    }

    List<String> logins = new ArrayList<String>();
    for (User user : ordered) {
      logins.add(user.getLogin());
    }
    return logins;
  }

  @Test
  @DisplayName("ordena da data de nascimento mais recente para a mais antiga")
  void ordenaDecrescente() {
    assertEquals(
      List.of("carla", "bruno", "ana"),
      loginsEmOrdem(user("ana", 1, 1, 1980), user("bruno", 1, 1, 1990), user("carla", 1, 1, 2000)));
  }

  @Test
  @DisplayName("desempata pelo mês quando o ano é igual")
  void desempataPeloMes() {
    assertEquals(
      List.of("marco", "janeiro"),
      loginsEmOrdem(user("janeiro", 10, 1, 1990), user("marco", 10, 3, 1990)));
  }

  @Test
  @DisplayName("desempata pelo dia quando ano e mês são iguais")
  void desempataPeloDia() {
    assertEquals(
      List.of("dia20", "dia05"),
      loginsEmOrdem(user("dia05", 5, 6, 1990), user("dia20", 20, 6, 1990)));
  }

  @Test
  @DisplayName("dois usuários com a mesma data de nascimento sobrevivem ao TreeSet")
  void naoDescartaNascidosNoMesmoDia() {
    // É o motivo de existir o desempate por login. Sem ele o comparador
    // retornaria 0 e o TreeSet trataria os dois como o mesmo elemento.
    List<String> logins = loginsEmOrdem(
      user("bruno", 1, 2, 1990),
      user("ana", 1, 2, 1990));

    assertEquals(2, logins.size());
    assertEquals(List.of("ana", "bruno"), logins);
  }

  @Test
  @DisplayName("comparar um usuário com ele mesmo devolve zero")
  void ehReflexivo() {
    // Sem isso TreeSet.contains e TreeSet.remove não encontram o elemento.
    User ana = user("ana", 1, 2, 1990);
    assertEquals(0, comparator.compare(ana, ana));
  }

  @Test
  @DisplayName("contains e remove funcionam dentro do TreeSet")
  void permiteBuscaERemocao() {
    User ana = user("ana", 1, 2, 1990);
    TreeSet<User> users = new TreeSet<User>(comparator);
    users.add(ana);
    users.add(user("bruno", 3, 4, 1995));

    assertTrue(users.contains(ana));
    assertTrue(users.remove(ana));
    assertEquals(1, users.size());
  }

  @Test
  @DisplayName("é antissimétrico: sinal de compare(a,b) é o oposto de compare(b,a)")
  void ehAntissimetrico() {
    User ana = user("ana", 1, 2, 1990);
    User bruno = user("bruno", 3, 4, 1995);

    assertEquals(
      Integer.signum(comparator.compare(ana, bruno)),
      -Integer.signum(comparator.compare(bruno, ana)));
  }

  @Test
  @DisplayName("é transitivo")
  void ehTransitivo() {
    User velho = user("velho", 1, 1, 1980);
    User meio = user("meio", 1, 1, 1990);
    User novo = user("novo", 1, 1, 2000);

    assertTrue(comparator.compare(novo, meio) < 0);
    assertTrue(comparator.compare(meio, velho) < 0);
    assertTrue(comparator.compare(novo, velho) < 0);
  }

  @Test
  @DisplayName("mesma data e mesmo login são o mesmo elemento")
  void mesmaIdentidadeColapsa() {
    // Correto: login é a identidade do usuário, então não é perda de dado.
    assertEquals(1, loginsEmOrdem(user("ana", 1, 2, 1990), user("ana", 1, 2, 1990)).size());
  }
}
