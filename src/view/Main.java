package view;

import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
    UserForm userForm = new UserForm();
    EmployeeForm employeeForm = new EmployeeForm();

    // Um unico Scanner sobre System.in para o programa inteiro, repassado aos
    // formularios. Fechar um Scanner fecha o System.in por baixo, entao o menu
    // aberto em seguida estourava NoSuchElementException.
    Scanner input = new Scanner(System.in);

    while (true) {
      System.out.print("\n\n=-=-=-=-=-=-=-=-=-=-=-=-=-= PAPERFLY =-=-=-=-=-=-=-=-=-=-=-=-=-= \n");
      System.out.print("1 - MENU DE USUARIOS \n");
      System.out.print("2 - MENU DE EMPREGADOS \n");
      System.out.print("3 - SAIR \n");
      System.out.print("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= \n");
      System.out.print("Digite uma opcao: ");

      int option = input.nextInt();

      if (option == 3) {
        System.out.print("\nbye.");
        break;
      }

      switch (option) {
        case 1:
          userForm.menu(input);
          break;

        case 2:
          employeeForm.menu(input);
          break;

        default:
          System.out.print("\nOpcao invalida!");
          break;
      }
    }

    input.close();
  }
}
