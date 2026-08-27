package view;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
    // Um unico Scanner sobre System.in para o programa inteiro. Fechar um
    // Scanner fecha o System.in por baixo, entao quem fecha e so o Main.
    Scanner scanner = new Scanner(System.in);
    ConsoleInput console = new ConsoleInput(scanner);

    try {
      if (!new LoginForm().authenticate(console)) {
        System.out.print("\nbye.");
        return;
      }

      menu(console);

    } catch (NoSuchElementException e) {
      System.out.println("\nEntrada encerrada.");
    } finally {
      scanner.close();
    }
  }

  private static void menu(ConsoleInput console) {
    UserForm userForm = new UserForm();
    EmployeeForm employeeForm = new EmployeeForm();

    while (true) {
      System.out.print("\n\n=-=-=-=-=-=-=-=-=-=-=-=-=-= PAPERFLY =-=-=-=-=-=-=-=-=-=-=-=-=-= \n");
      System.out.print("1 - MENU DE USUÁRIOS \n");
      System.out.print("2 - MENU DE EMPREGADOS \n");
      System.out.print("3 - SAIR \n");
      System.out.print("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= \n");

      int option = console.readIntInRange("Digite uma opção: ", 1, 3);

      if (option == 3) {
        System.out.print("\nbye.");
        return;
      }

      if (option == 1) {
        userForm.menu(console);
      } else {
        employeeForm.menu(console);
      }
    }
  }
}
