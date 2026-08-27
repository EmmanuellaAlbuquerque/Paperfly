package infra;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Abertura de conexão SQLite e criação do schema.
 *
 * O schema vive em src/main/resources/schema.sql e é versionado junto com o
 * código; aqui ele só é aplicado. Todos os comandos são CREATE ... IF NOT
 * EXISTS, então rodar a cada abertura é idempotente e barato.
 */
public final class Database {
  private static final String SCHEMA_RESOURCE = "/schema.sql";

  /** Arquivo usado quando nenhum outro e informado. */
  public static final String DEFAULT_FILE = "paperfly.db";

  private Database() {
  }

  public static Connection open(String databaseFile) throws SQLException {
    Connection connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile);

    try (Statement statement = connection.createStatement()) {
      // O SQLite ignora ON DELETE CASCADE sem este pragma, por conexão.
      statement.execute("PRAGMA foreign_keys = ON");
    }

    createSchema(connection);
    return connection;
  }

  private static void createSchema(Connection connection) throws SQLException {
    // Os comentários saem antes do split: um '--' pode conter ';' e partiria um
    // comando ao meio. E cada comando precisa do próprio Statement, porque o
    // driver finaliza o anterior a cada execute() e o reuso falha.
    for (String command : stripComments(readSchema()).split(";")) {
      if (command.trim().isEmpty()) {
        continue;
      }
      try (Statement statement = connection.createStatement()) {
        statement.execute(command);
      }
    }
  }

  private static String stripComments(String sql) {
    StringBuilder stripped = new StringBuilder();

    for (String line : sql.split("\n")) {
      int comment = line.indexOf("--");
      stripped.append(comment >= 0 ? line.substring(0, comment) : line).append('\n');
    }
    return stripped.toString();
  }

  private static String readSchema() throws SQLException {
    try (InputStream schema = Database.class.getResourceAsStream(SCHEMA_RESOURCE)) {
      if (schema == null) {
        throw new SQLException("schema.sql não encontrado no classpath.");
      }
      return new String(schema.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new SQLException("Falha ao ler schema.sql.", e);
    }
  }
}
