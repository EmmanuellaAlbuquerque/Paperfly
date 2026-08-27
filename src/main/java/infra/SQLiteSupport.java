package infra;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import business.model.Date;
import business.model.Salary;
import business.model.User;

/**
 * Conversões e consultas compartilhadas pelas duas persistências SQLite.
 */
final class SQLiteSupport {

  private SQLiteSupport() {
  }

  /** Datas são gravadas como ISO-8601 (YYYY-MM-DD), que ordena como texto. */
  static String toIso(Date date) {
    return String.format("%04d-%02d-%02d", date.getYear(), date.getMonth(), date.getDay());
  }

  static Date fromIso(String iso) {
    String[] parts = iso.split("-");
    return new Date(Integer.parseInt(parts[2]), Integer.parseInt(parts[1]), Integer.parseInt(parts[0]));
  }

  static long insertUser(java.sql.Connection connection, User user, String role) throws SQLException {
    String sql = "INSERT INTO user (login, password_hash, birth_date, kind_vacation, role) VALUES (?, ?, ?, ?, ?)";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, user.getLogin());
      statement.setString(2, user.getPassword());
      statement.setString(3, toIso(user.getBirthDate()));
      statement.setString(4, user.getKindVacation());
      statement.setString(5, role);
      statement.executeUpdate();
    }

    try (PreparedStatement statement = connection.prepareStatement("SELECT last_insert_rowid()");
         ResultSet keys = statement.executeQuery()) {
      keys.next();
      return keys.getLong(1);
    }
  }

  static void insertSalaries(java.sql.Connection connection, long userId, User user) throws SQLException {
    String sql = "INSERT INTO salary (user_id, price, years_of_work, effective_date) VALUES (?, ?, ?, ?)";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      for (Salary salary : user.getSalaries()) {
        statement.setLong(1, userId);
        statement.setDouble(2, salary.getPrice());
        statement.setInt(3, salary.getYearsOfWork());
        statement.setString(4, toIso(salary.getEffectiveDate()));
        statement.addBatch();
      }
      statement.executeBatch();
    }
  }

  static void loadSalaries(java.sql.Connection connection, long userId, User user) throws SQLException {
    String sql = "SELECT price, years_of_work, effective_date FROM salary WHERE user_id = ? ORDER BY id";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setLong(1, userId);

      try (ResultSet rows = statement.executeQuery()) {
        while (rows.next()) {
          user.getSalaries().add(new Salary(
            rows.getDouble("price"),
            rows.getInt("years_of_work"),
            fromIso(rows.getString("effective_date"))));
        }
      }
    }
  }

  static void deleteAllWithRole(java.sql.Connection connection, String role) throws SQLException {
    // ON DELETE CASCADE cuida de employee e salary.
    try (PreparedStatement statement = connection.prepareStatement("DELETE FROM user WHERE role = ?")) {
      statement.setString(1, role);
      statement.executeUpdate();
    }
  }
}
