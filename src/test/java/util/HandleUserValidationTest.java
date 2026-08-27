package util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import business.model.Date;

class HandleUserValidationTest {

  @Nested
  @DisplayName("verifyLogin")
  class VerifyLogin {

    @ParameterizedTest
    @ValueSource(strings = {
      "a",                          // limite inferior: 1 caractere
      "ana",
      "abcdefghijklmnopqrst",       // limite superior: exatamente 20
      "AnaMaria"                    // maiúsculas são aceitas
    })
    void aceitaLoginSoComLetras(String login) {
      assertDoesNotThrow(() -> HandleUserValidation.verifyLogin(login));
    }

    @ParameterizedTest
    @ValueSource(strings = {
      "",                           // vazio
      "abcdefghijklmnopqrstu",      // 21, um a mais que o limite
      "ana1",                       // dígito no fim
      "1ana",                       // dígito no começo
      "ana silva",                  // espaço
      "ana_silva",                  // símbolo
      "José"                        // acento: a regex é [a-zA-Z], não aceita
    })
    void rejeitaLoginForaDaRegra(String login) {
      assertThrows(UserLoginException.class, () -> HandleUserValidation.verifyLogin(login));
    }

    @Test
    @DisplayName("login nulo estoura NullPointerException, não UserLoginException")
    void loginNuloEstoura() {
      // Comportamento atual, registrado para que uma mudança seja deliberada:
      // a validação chama login.matches sem checar nulo.
      assertThrows(NullPointerException.class, () -> HandleUserValidation.verifyLogin(null));
    }
  }

  @Nested
  @DisplayName("verifyPassword")
  class VerifyPassword {

    @ParameterizedTest
    @ValueSource(strings = {
      "abcdef12",                   // limite inferior: 8 caracteres, 2 dígitos
      "abcdefgh1234",               // limite superior: 12
      "12345678"                    // só dígitos passa: a regra exige no mínimo 2
    })
    void aceitaSenhaDentroDaRegra(String password) {
      assertDoesNotThrow(() -> HandleUserValidation.verifyPassword(password));
    }

    @ParameterizedTest
    @ValueSource(strings = {
      "",                           // vazio
      "abcdefg1",                   // 8 caracteres mas só 1 dígito
      "abcde12",                    // 7, um a menos que o limite
      "abcdefghi1234",              // 13, um a mais que o limite
      "abcdef12!",                  // símbolo não é alfanumérico
      "abcdef 12"                   // espaço
    })
    void rejeitaSenhaForaDaRegra(String password) {
      assertThrows(UserPasswordException.class, () -> HandleUserValidation.verifyPassword(password));
    }
  }

  @Nested
  @DisplayName("verifyDate")
  class VerifyDate {

    @Test
    void aceitaDataComum() {
      assertDoesNotThrow(() -> HandleUserValidation.verifyDate(new Date(1, 2, 1990)));
    }

    @Test
    @DisplayName("29 de fevereiro é aceito em ano bissexto e recusado fora dele")
    void trataAnoBissexto() {
      assertDoesNotThrow(() -> HandleUserValidation.verifyDate(new Date(29, 2, 2000)));
      assertThrows(DateFormatException.class,
        () -> HandleUserValidation.verifyDate(new Date(29, 2, 2019)));
    }

    @Test
    @DisplayName("dia 31 é aceito em janeiro e recusado em fevereiro")
    void respeitaODiaMaximoDoMes() {
      assertDoesNotThrow(() -> HandleUserValidation.verifyDate(new Date(31, 1, 2020)));
      assertThrows(DateFormatException.class,
        () -> HandleUserValidation.verifyDate(new Date(31, 2, 2020)));
      assertThrows(DateFormatException.class,
        () -> HandleUserValidation.verifyDate(new Date(30, 2, 2020)));
    }

    @Test
    void rejeitaDiaEMesForaDoIntervalo() {
      assertThrows(DateFormatException.class,
        () -> HandleUserValidation.verifyDate(new Date(0, 1, 2020)));
      assertThrows(DateFormatException.class,
        () -> HandleUserValidation.verifyDate(new Date(32, 1, 2020)));
      assertThrows(DateFormatException.class,
        () -> HandleUserValidation.verifyDate(new Date(1, 13, 2020)));
      assertThrows(DateFormatException.class,
        () -> HandleUserValidation.verifyDate(new Date(1, 0, 2020)));
    }

    @Test
    @DisplayName("anos anteriores a 1600 são recusados pela regex")
    void temPisoDeAno() {
      // Fronteira real da expressão regular, não uma regra de negócio escrita
      // em algum lugar. Registrada aqui porque surpreende.
      assertThrows(DateFormatException.class,
        () -> HandleUserValidation.verifyDate(new Date(1, 2, 1599)));
      assertDoesNotThrow(() -> HandleUserValidation.verifyDate(new Date(1, 2, 1600)));
    }
  }
}
