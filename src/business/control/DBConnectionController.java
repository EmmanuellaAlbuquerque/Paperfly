package business.control;

import java.io.EOFException;
import java.io.FileNotFoundException;
import java.io.InvalidClassException;
import java.io.StreamCorruptedException;
import java.util.TreeSet;

import infra.IPersistence;
import util.InfraException;

public class DBConnectionController<E> {
  private IPersistence<E> iPersistence;

  public DBConnectionController(IPersistence<E> iPersistence) {
    this.iPersistence = iPersistence;
  }
  
  public TreeSet<E> loadFromDatabase(String filename) {
    try {
      return iPersistence.loadUsers(filename);
    } catch (InfraException e) {
      System.out.println(e.getMessage() + " " + describeCause(filename, e.getCause()));
    }
    // Nunca devolve null: os chamadores repassam esse retorno direto para
    // setUsers/setEmployees e um null estouraria na primeira operação.
    return new TreeSet<E>();
  }

  private String describeCause(String filename, Throwable cause) {
    if (cause instanceof InvalidClassException) {
      return "O arquivo '" + filename + "' foi gravado por outra versão da classe (schema incompatível).";
    }
    if (cause instanceof StreamCorruptedException || cause instanceof EOFException) {
      return "O arquivo '" + filename + "' está corrompido ou foi truncado.";
    }
    if (cause instanceof ClassNotFoundException) {
      return "Classe ausente no classpath ao desserializar '" + filename + "'.";
    }
    if (cause instanceof FileNotFoundException) {
      return "O arquivo '" + filename + "' existe mas não pôde ser aberto (permissão?).";
    }
    return "Causa não identificada: " + cause + ".";
  }

  public void saveInDatabase(TreeSet<E> users, String filename) {
    try {
      iPersistence.saveUsers(users, filename);
    } catch (InfraException e) {
      System.out.print(e.getMessage());
      // e1.printStackTrace();
    }
  }
}
