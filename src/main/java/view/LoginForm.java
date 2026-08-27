package view;

import business.authentication.GmailAuthenticationAdapter;
import business.authentication.LinkedinAuthenticationAdapter;
import business.authentication.LoginAuthentication;
import business.control.CompanyFacade;

/**
 * Porta de entrada do sistema: nenhum menu é alcançável sem passar por aqui.
 *
 * O login local é conferido contra a base de usuários. As opções de Gmail e
 * Linkedin passam pelos Adapters, que são stubs e aceitam qualquer credencial
 * — a integração externa nunca foi implementada.
 */
public class LoginForm {

  public boolean authenticate(ConsoleInput console) {
    CompanyFacade companyFacade = CompanyFacade.getInstance();

    // Bootstrap: com a base vazia nao existe credencial possivel, e exigir
    // login trancaria o sistema para fora de si mesmo. Liberado apenas
    // enquanto nao houver nenhum usuario cadastrado.
    if (!companyFacade.hasRegisteredUsers()) {
      System.out.println("\nNenhum usuário cadastrado. Acesso liberado para o cadastro inicial.");
      return true;
    }

    while (true) {
      System.out.print("\n\n=-=-=-=-=-=-=-=-=-=-=-=-=-= LOGIN =-=-=-=-=-=-=-=-=-=-=-=-=-= \n");
      System.out.print("1 - ENTRAR COM LOGIN E SENHA \n");
      System.out.print("2 - Sign In with Gmail \n");
      System.out.print("3 - Sign In with Linkedin \n");
      System.out.print("4 - SAIR \n");
      System.out.print("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= \n");

      int option = console.readIntInRange("Digite uma opção: ", 1, 4);

      switch (option) {
        case 1: {
          String login = console.readText("Login: ");
          String password = console.readText("Senha: ");

          if (companyFacade.authenticate(login, password)) {
            System.out.println("\nAutenticado como " + login + ".");
            return true;
          }
          System.out.println("\nLogin ou senha inválidos.");
          break;
        }

        case 2: {
          LoginAuthentication loginAuthentication = new GmailAuthenticationAdapter();
          String email = console.readText("E-mail: ");
          String password = console.readText("Senha: ");

          if (loginAuthentication.authenticate(email, password, 0)) {
            System.out.println("\nVocê se autenticou com sucesso pelo Gmail!");
            return true;
          }
          System.out.println("\nNão foi possível se autenticar pelo Gmail!");
          break;
        }

        case 3: {
          LoginAuthentication loginAuthentication = new LinkedinAuthenticationAdapter();
          int phone = console.readInt("Telefone (só dígitos): ");
          String password = console.readText("Senha: ");

          if (loginAuthentication.authenticate(null, password, phone)) {
            System.out.println("\nVocê se autenticou com sucesso pelo Linkedin!");
            return true;
          }
          System.out.println("\nNão foi possível se autenticar pelo Linkedin!");
          break;
        }

        default:
          return false;
      }
    }
  }
}
