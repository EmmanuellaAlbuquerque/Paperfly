package view;

import java.util.Scanner;

import business.model.Date;
import util.DateFormatException;
import util.HandleUserValidation;
import util.UserLoginException;
import util.UserPasswordException;

/**
 * Leitura de console com re-prompt em entrada inválida.
 *
 * Toda a validação de domínio é delegada a HandleUserValidation, para que as
 * regras de login, senha e data existam num lugar só.
 *
 * A leitura é sempre por linha inteira: nomes e endereços contêm espaços, e
 * misturar next()/nextInt() com nextLine() deixa o '\n' pendente no buffer.
 */
public class ConsoleInput {
  private final Scanner input;

  public ConsoleInput(Scanner input) {
    this.input = input;
  }

  private String readLine(String prompt) {
    System.out.print(prompt);
    return input.nextLine().trim();
  }

  public String readText(String prompt) {
    while (true) {
      String value = readLine(prompt);
      if (!value.isEmpty()) {
        return value;
      }
      System.out.println("  - o campo não pode ficar vazio.");
    }
  }

  public String readLogin(String prompt) {
    while (true) {
      String value = readLine(prompt);
      try {
        HandleUserValidation.verifyLogin(value);
        return value;
      } catch (UserLoginException e) {
        System.out.println("  " + e.getMessage());
      }
    }
  }

  public String readPassword(String prompt) {
    while (true) {
      String value = readLine(prompt);
      try {
        HandleUserValidation.verifyPassword(value);
        return value;
      } catch (UserPasswordException e) {
        System.out.println("  " + e.getMessage());
      }
    }
  }

  public Date readBirthDate() {
    while (true) {
      int day = readInt("Dia de nascimento[DD]: ");
      int month = readInt("Mês de nascimento[MM]: ");
      int year = readInt("Ano do nascimento[YYYY]: ");

      Date birthDate = new Date(day, month, year);
      try {
        HandleUserValidation.verifyDate(birthDate);
        return birthDate;
      } catch (DateFormatException e) {
        System.out.println("  " + e.getMessage());
      }
    }
  }

  public int readInt(String prompt) {
    while (true) {
      String value = readLine(prompt);
      try {
        return Integer.parseInt(value);
      } catch (NumberFormatException e) {
        System.out.println("  - informe um número inteiro.");
      }
    }
  }

  public int readIntInRange(String prompt, int min, int max) {
    while (true) {
      int value = readInt(prompt);
      if (value >= min && value <= max) {
        return value;
      }
      System.out.println("  - informe um valor entre " + min + " e " + max + ".");
    }
  }

  public double readDouble(String prompt) {
    while (true) {
      String value = readLine(prompt).replace(',', '.');
      try {
        return Double.parseDouble(value);
      } catch (NumberFormatException e) {
        System.out.println("  - informe um número.");
      }
    }
  }

  public double readPositiveDouble(String prompt) {
    while (true) {
      double value = readDouble(prompt);
      if (value > 0) {
        return value;
      }
      System.out.println("  - informe um valor maior que zero.");
    }
  }

  public boolean hasMoreInput() {
    return input.hasNextLine();
  }
}
