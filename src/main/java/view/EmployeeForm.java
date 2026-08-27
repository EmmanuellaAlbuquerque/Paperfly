package view;

import java.util.ArrayList;
import java.util.Random;

import business.control.EmployeeController;
import business.model.CalculateBonus;
import business.model.CalculateBonusDecrease;
import business.model.CalculateBonusIncrease;
import business.model.Date;
import business.model.DividedVacationBuilder;
import business.model.Employee;
import business.model.Salary;
import business.model.UnifiedVacationBuilder;
import business.model.Vacation;
import business.model.VacationDirector;

public class EmployeeForm {
  public void menu(ConsoleInput console) {

    EmployeeController employeeController = new EmployeeController();

    while (true) {

    System.out.print("\n\n=-=-=-=-=-=-=-=-=-=-=-=-=-= MENU =-=-=-=-=-=-=-=-=-=-=-=-=-= \n");
    System.out.print("1 - ADICIONAR EMPREGADO \n");
    System.out.print("2 - ATUALIZAR EMPREGADO \n");
    System.out.print("3 - LISTAR EMPREGADOS \n");
    System.out.print("4 - PESQUISAR EMPREGADOS \n");
    System.out.print("5 - DEFINIR FÉRIAS \n");
    System.out.print("6 - DESFAZER ÚLTIMA ALTERAÇÃO \n");
    System.out.print("7 - GET EMPLOYEE SET \n");
    System.out.print("8 - VOLTAR \n");
    System.out.print("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= \n");

    int option = console.readIntInRange("Digite uma opção: ", 1, 8);

    if (option == 8) {
      return;
    }

    switch (option) {
      case 1: {
        System.out.println("\nAdicionar Empregado");

        Vacation vacation = buildVacation(console);
        // O ID e atribuido pelo sistema, nao digitado.
        String employeeId = generateRandomEmployeeID();

        String fullname = console.readText("Nome completo: ");
        String password = console.readPassword("Senha: ");
        Date birthDate = console.readBirthDate();
        String address = console.readText("Endereço: ");
        String email = console.readText("E-mail: ");
        String phone = console.readText("Telefone: ");

        employeeController.add(vacation.getKindVacation(), employeeId, password, birthDate,
          fullname, address, email, phone);
        System.out.println("Empregado cadastrado com o ID " + employeeId + ".");
        break;
      }

      case 2: {
        System.out.println("\nAtualizar Empregado");

        Employee stored = findEmployee(console, employeeController);
        if (stored == null) {
          break;
        }
        System.out.println("Atual -> " + stored.toString());

        Employee employee = new Employee(stored.getKindVacation(), stored.getLogin(),
          stored.getPassword(), stored.getBirthDate(), stored.getFullname(),
          console.readText("Novo endereço: "),
          console.readText("Novo e-mail: "),
          console.readText("Novo telefone: "));

        // O salario atual so e perguntado quando ainda nao existe historico;
        // caso contrario a base e o ultimo registrado, senao a lista duplicaria
        // a cada atualizacao.
        ArrayList<Salary> salaries = new ArrayList<Salary>(stored.getSalaries());
        Salary actualSalary;

        if (salaries.isEmpty()) {
          actualSalary = new Salary(console.readPositiveDouble("Salário atual: "),
            console.readInt("Anos de trabalho: "));
          salaries.add(actualSalary);
        } else {
          actualSalary = salaries.get(salaries.size() - 1);
          System.out.println("Salário atual: " + actualSalary.toString());
        }

        employee.setBankOfHours(console.readInt("Saldo do banco de horas (+ extra / - devidas): "));
        employee.setSalaries(salaries);

        // A estrategia e escolhida pelo sinal do saldo. Antes o formulario
        // instanciava CalculateBonusIncrease fixo, o que esvaziava o Strategy.
        CalculateBonus calculateBonusStrategy = employee.getBankOfHours() >= 0
          ? new CalculateBonusIncrease()
          : new CalculateBonusDecrease();

        double bonus = calculateBonusStrategy.CalculateBankOfHoursBonus(employee);
        System.out.println("Estratégia: " + calculateBonusStrategy.getClass().getSimpleName()
          + " | bônus: " + bonus);

        if (bonus != 0) {
          salaries.add(new Salary(actualSalary.getPrice() + bonus, actualSalary.getYearsOfWork() + 1));
          employee.setSalaries(salaries);
        }

        employeeController.update(employee);
        break;
      }

      case 3:
        System.out.println("\nListar Empregados");
        employeeController.listAll(employeeController.getEmployees());
        break;

      case 4: {
        System.out.println("\nPesquisar Empregados");

        String fullname = console.readText("Nome completo: ");
        Employee employeeSearch = new Employee("default", "default", "default", new Date(1, 1, 2000),
          fullname, "default", "default", "default");
        System.out.println("Pesquisando: " + employeeSearch.getFullname() + " ...");
        employeeController.search(employeeSearch);
        break;
      }

      case 5: {
        System.out.println("\nDefinir tipo de férias");

        Employee stored = findEmployee(console, employeeController);
        if (stored == null) {
          break;
        }

        Vacation vacation = buildVacation(console);

        Employee employee = new Employee(vacation.getKindVacation(), stored.getLogin(),
          stored.getPassword(), stored.getBirthDate(), stored.getFullname(),
          stored.getAddress(), stored.getEmail(), stored.getPhone());
        employee.setSalaries(new ArrayList<Salary>(stored.getSalaries()));
        employee.setBankOfHours(stored.getBankOfHours());

        employeeController.update(employee);
        System.out.println("usuario: " + employee.getFullname()
          + "\nférias: " + vacation.getKindVacation());
        break;
      }

      case 6:
        System.out.println("\nDesfazer última alteração");
        employeeController.undoEmployeesUpdate();
        break;

      case 7:
        System.out.println("\nEmployee SET");
        employeeController.listAll(employeeController.getEmployeesSet());
        break;

      default:
        System.out.print("\nOpção inválida!");
        break;
    }}
  }

  /** Builder de férias: o tipo escolhido define qual construtor concreto roda. */
  private Vacation buildVacation(ConsoleInput console) {
    int kind = console.readIntInRange("Tipo de férias: (1) Unificadas ou (2) Divididas: ", 1, 2);

    VacationDirector vacationDirector = kind == 1
      ? new VacationDirector(new UnifiedVacationBuilder())
      : new VacationDirector(new DividedVacationBuilder());

    vacationDirector.buildKindVacation();
    return vacationDirector.getVacation();
  }

  private Employee findEmployee(ConsoleInput console, EmployeeController employeeController) {
    String employeeId = console.readText("ID do empregado: ");
    Employee stored = employeeController.returnEmployee(employeeId, employeeController.getEmployees());

    if (stored == null) {
      System.out.println("Empregado não encontrado: " + employeeId);
    }
    return stored;
  }

  public static String generateRandomEmployeeID() {
    int finalNumbers = 1000 + new Random().nextInt(9000);
    String AlphaNumericString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ" + "0123456789"; 
    StringBuilder sb = new StringBuilder(9); 

    for (int i = 0; i < 9; i++) {  
      int index = (int)(AlphaNumericString.length() * Math.random());
      sb.append(AlphaNumericString.charAt(index)); 
    } 
    return sb.toString() + "-" + finalNumbers;
  }
}
