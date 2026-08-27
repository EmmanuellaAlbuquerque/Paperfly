package infra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;

import business.model.User;
import util.InfraException;

/**
 * Persistência de usuários comuns em SQLite.
 *
 * O parâmetro `filename` da interface IPersistence continua chegando de
 * business.control como "database-users.bin". Ele deixou de ser um caminho de
 * arquivo e passou a ser apenas o nome lógico da coleção: quem separa usuários
 * de empregados agora é a coluna `role`. Manter a assinatura foi o que permitiu
 * trocar a persistência sem tocar em business.control.
 */
public class UserSQLitePersistence implements IPersistence<User> {
  private static final String ROLE = "USER";

  private final String databaseFile;

  public UserSQLitePersistence() {
    this(Database.defaultFile());
  }

  public UserSQLitePersistence(String databaseFile) {
    this.databaseFile = databaseFile;
  }

  @Override
  public TreeSet<User> loadUsers(String filename) throws InfraException {
    TreeSet<User> users = new TreeSet<User>();
    String sql = "SELECT id, login, password_hash, birth_date, kind_vacation FROM user WHERE role = ?";

    try (Connection connection = Database.open(databaseFile);
         PreparedStatement statement = connection.prepareStatement(sql)) {

      statement.setString(1, ROLE);

      // O ResultSet precisa ser consumido por inteiro antes de qualquer outra
      // consulta na mesma conexão: o driver invalida o cursor aberto.
      Map<Long, User> byId = new LinkedHashMap<Long, User>();

      try (ResultSet rows = statement.executeQuery()) {
        while (rows.next()) {
          User user = new User(
            rows.getString("kind_vacation"),
            rows.getString("login"),
            null,
            SQLiteSupport.fromIso(rows.getString("birth_date")));
          user.setPasswordHash(rows.getString("password_hash"));

          byId.put(rows.getLong("id"), user);
        }
      }

      for (Map.Entry<Long, User> entry : byId.entrySet()) {
        SQLiteSupport.loadSalaries(connection, entry.getKey(), entry.getValue());
        users.add(entry.getValue());
      }

      System.out.println("Carregando...<users>");

    } catch (SQLException e) {
      throw new InfraException("Não foi possível carregar os usuários: " + e.getMessage() + ".", e);
    }

    return users;
  }

  @Override
  public void saveUsers(TreeSet<User> users, String filename) throws InfraException {
    System.out.println("Salvando...<users>");

    Connection connection = null;
    try {
      connection = Database.open(databaseFile);
      connection.setAutoCommit(false);

      // A interface entrega sempre a coleção inteira, então a gravação é uma
      // substituição total dentro de uma transação.
      SQLiteSupport.deleteAllWithRole(connection, ROLE);

      for (User user : users) {
        long userId = SQLiteSupport.insertUser(connection, user, ROLE);
        SQLiteSupport.insertSalaries(connection, userId, user);
      }

      connection.commit();

    } catch (SQLException e) {
      rollback(connection);
      throw new InfraException("Não foi possível salvar os usuários: " + e.getMessage() + ".", e);
    } finally {
      close(connection);
    }
  }

  static void rollback(Connection connection) {
    if (connection != null) {
      try {
        connection.rollback();
      } catch (SQLException ignored) {
        // a exceção original é mais informativa que a falha do rollback
      }
    }
  }

  static void close(Connection connection) {
    if (connection != null) {
      try {
        connection.close();
      } catch (SQLException ignored) {
        // idem
      }
    }
  }
}
