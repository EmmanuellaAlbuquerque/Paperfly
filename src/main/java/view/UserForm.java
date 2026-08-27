package view;

import business.control.CompanyFacade;
import business.model.Salary;

public class UserForm {
  public void menu(ConsoleInput console) {
    CompanyFacade companyFacade = CompanyFacade.getInstance();

    while (true) {

    System.out.print("\n\n=-=-=-=-=-=-=-=-=-=-=-=-=-= MENU =-=-=-=-=-=-=-=-=-=-=-=-=-= \n");
    System.out.print("1 - ADICIONAR USUÁRIOS \n");
    System.out.print("2 - REMOVER USUÁRIO \n");
    System.out.print("3 - LISTAR POR ORDEM ALFABÉTICA CRESCENTE  \n");
    System.out.print("4 - LISTAR POR DATA DE NASCIMENTO DESCRESCENTE \n");
    System.out.print("5 - REGISTRAR SALÁRIO DE UM USUÁRIO \n");
    System.out.print("6 - VOLTAR \n");
    System.out.print("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= \n");

    int option = console.readIntInRange("Digite uma opção: ", 1, 6);

    if (option == 6) {
      return;
    }

    switch (option) {
      case 1: {
        System.out.println("\nAdicionar Usuários");

        String[] param = new String[5];
        param[0] = console.readLogin("Login: ");
        param[1] = console.readPassword("Senha: ");

        // A data e lida por ConsoleInput, que ja re-pergunta ate passar por
        // HandleUserValidation.verifyDate.
        business.model.Date birthDate = console.readBirthDate();
        param[2] = String.valueOf(birthDate.getDay());
        param[3] = String.valueOf(birthDate.getMonth());
        param[4] = String.valueOf(birthDate.getYear());

        companyFacade.addUsers(param);
        break;
      }

      case 2: {
        System.out.println("\nRemover usuário");
        // readText e nao readLogin: um login ja gravado deve poder ser removido
        // mesmo que nao passe nas regras de formato atuais.
        companyFacade.removeUsers(console.readText("Login: "));
        break;
      }

      case 3:
        companyFacade.listAllAlphabetical();
        break;

      case 4:
        companyFacade.listAllByBirthDate();
        break;

      case 5: {
        System.out.println("\nRegistrar salário");
        String userlogin = console.readText("Login: ");
        double price = console.readPositiveDouble("Preço: ");
        int yearsOfWork = console.readInt("Anos de trabalho: ");

        companyFacade.registerNewSalary(userlogin, new Salary(price, yearsOfWork));
        break;
      }

      default:
        System.out.print("\nOpção inválida!");
        break;
    }
  }}

}
