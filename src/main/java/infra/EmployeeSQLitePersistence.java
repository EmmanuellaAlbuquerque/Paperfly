package infra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;

import business.model.Employee;
import util.InfraException;

/**
 * Persistência de empregados em SQLite.
 *
 * Um empregado é uma linha em `user` com role='EMPLOYEE' mais uma linha em
 * `employee` com os atributos adicionais. Ver UserSQLitePersistence sobre o
 * parâmetro `filename`, que virou nome lógico da coleção.
 */
public class EmployeeSQLitePersistence implements IPersistence<Employee> {
  private static final String ROLE = "EMPLOYEE";

  private final String databaseFile;

  public EmployeeSQLitePersistence() {
    this(Database.defaultFile());
  }

  public EmployeeSQLitePersistence(String databaseFile) {
    this.databaseFile = databaseFile;
  }

  @Override
  public TreeSet<Employee> loadUsers(String filename) throws InfraException {
    TreeSet<Employee> employees = new TreeSet<Employee>();
    String sql = "SELECT u.id, u.login, u.password_hash, u.birth_date, u.kind_vacation,"
      + " e.fullname, e.address, e.email, e.phone, e.bank_of_hours"
      + " FROM user u JOIN employee e ON e.user_id = u.id WHERE u.role = ?";

    try (Connection connection = Database.open(databaseFile);
         PreparedStatement statement = connection.prepareStatement(sql)) {

      statement.setString(1, ROLE);

      // Ver UserSQLitePersistence: o cursor tem de fechar antes da consulta
      // de salários.
      Map<Long, Employee> byId = new LinkedHashMap<Long, Employee>();

      try (ResultSet rows = statement.executeQuery()) {
        while (rows.next()) {
          Employee employee = new Employee(
            rows.getString("kind_vacation"),
            rows.getString("login"),
            null,
            SQLiteSupport.fromIso(rows.getString("birth_date")),
            rows.getString("fullname"),
            rows.getString("address"),
            rows.getString("email"),
            rows.getString("phone"));
          employee.setPasswordHash(rows.getString("password_hash"));
          employee.setBankOfHours(rows.getInt("bank_of_hours"));

          byId.put(rows.getLong("id"), employee);
        }
      }

      for (Map.Entry<Long, Employee> entry : byId.entrySet()) {
        SQLiteSupport.loadSalaries(connection, entry.getKey(), entry.getValue());
        employees.add(entry.getValue());
      }

      System.out.println("Carregando...<users>");

    } catch (SQLException e) {
      throw new InfraException("Não foi possível carregar os empregados: " + e.getMessage() + ".", e);
    }

    return employees;
  }

  @Override
  public void saveUsers(TreeSet<Employee> employees, String filename) throws InfraException {
    System.out.println("Salvando...<users>");

    Connection connection = null;
    try {
      connection = Database.open(databaseFile);
      connection.setAutoCommit(false);

      SQLiteSupport.deleteAllWithRole(connection, ROLE);

      String sql = "INSERT INTO employee (user_id, fullname, address, email, phone, bank_of_hours)"
        + " VALUES (?, ?, ?, ?, ?, ?)";

      for (Employee employee : employees) {
        long userId = SQLiteSupport.insertUser(connection, employee, ROLE);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
          statement.setLong(1, userId);
          statement.setString(2, employee.getFullname());
          statement.setString(3, employee.getAddress());
          statement.setString(4, employee.getEmail());
          statement.setString(5, employee.getPhone());
          statement.setInt(6, employee.getBankOfHours());
          statement.executeUpdate();
        }

        SQLiteSupport.insertSalaries(connection, userId, employee);
      }

      connection.commit();

    } catch (SQLException e) {
      UserSQLitePersistence.rollback(connection);
      throw new InfraException("Não foi possível salvar os empregados: " + e.getMessage() + ".", e);
    } finally {
      UserSQLitePersistence.close(connection);
    }
  }
}
