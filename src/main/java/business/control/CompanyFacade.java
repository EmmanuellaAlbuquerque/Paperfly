package business.control;

import business.model.Salary;
import business.model.User;

public class CompanyFacade {
  public static CompanyFacade instance;
  protected UserController userController;
  protected SalaryController salaryController;

  protected CompanyFacade() {
    userController = new UserController();
    salaryController = new SalaryController();
  }

  public static CompanyFacade getInstance() {
    if (instance == null) {
      instance = new CompanyFacade();
    }

    return instance;
  }

  public Boolean hasRegisteredUsers() {
    return userController.hasRegisteredUsers();
  }

  public Boolean authenticate(String login, String password) {
    return userController.authenticate(login, password);
  }

  public Boolean addUsers(String[] param) {
    return userController.add(param);
  }

  public Boolean removeUsers(String login) {
    return userController.del(login);
  }

  public Boolean registerNewSalary(String login, Salary salary) {
    User user = userController.containsLogin(login);
    if (user != null) {
      if (user.getSalaries() != null) {
        user.getSalaries().forEach((historySalary) -> {
          salaryController.add(historySalary);
        });
      }
      salaryController.add(salary);
      salaryController.listAll();
      user.setSalaries(salaryController.getSalaries());
      userController.getDbConnection().saveInDatabase(userController.getUsers(), "database-users.bin");
      return true;
    }
    else {
      System.out.println("Usuário não existe");
      return false;
    }
  }
   public java.util.TreeSet<User> getUsers() {
    return userController.getUsers();
  }

  public User findUser(String login) {
    return userController.containsLogin(login);
  }

  public void listAllAlphabetical() {
    userController.listAllAlphabetical();
  }

  public void listAllByBirthDate() {
    userController.listAllByBirthDate();
  }

}
