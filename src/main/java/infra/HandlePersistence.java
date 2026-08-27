package infra;
import util.InfraException;

import java.io.File;
import java.io.IOException;
import java.util.TreeSet;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class HandlePersistence<E> {

  public void writeBinaryFile(TreeSet<E> users, String filename) throws IOException {
    File file = new File(filename);
    try {
      file.delete();
      file.createNewFile();

      ObjectOutputStream objOutput = new ObjectOutputStream(new FileOutputStream(file));
      objOutput.writeObject(users);
      objOutput.close();

    } catch(IOException errorIO) {
        throw errorIO;
    }
  }

  public TreeSet<E> readBinaryFile(String filename) throws IOException, ClassNotFoundException {
    TreeSet<E> users = new TreeSet<E>();
    try {
      File file = new File(filename);
      if(file.exists()) {
        ObjectInputStream objInput = new ObjectInputStream(new FileInputStream(file));
        users = (TreeSet<E>)objInput.readObject();
        objInput.close();
      }
    } catch(IOException errorIO) {
        throw errorIO;
    } catch(ClassNotFoundException errorClass) {
        throw errorClass;
    }
    return(users);
  }

  public TreeSet<E> load(String filename) throws InfraException {
    TreeSet<E> usersFile = new TreeSet<E>();

    // Arquivo ausente e primeira execução, não é erro: distingue esse caso de
    // um arquivo presente porém ilegível, que sobe como InfraException.
    if (!new File(filename).exists()) {
      System.out.println("Arquivo '" + filename + "' ainda não existe. Iniciando base vazia.");
      return usersFile;
    }

    try {
      usersFile = readBinaryFile(filename);
      System.out.println("Carregando...<users>");

    } catch (IOException | ClassNotFoundException e) {
      throw new InfraException("Não foi possível carregar os usuários.", e);
    }
    return usersFile;
  }

  public void save(TreeSet<E> users, String filename) throws InfraException {
    TreeSet<E> usersFile = new TreeSet<E>();

    usersFile.addAll(users);
    System.out.println("Salvando...<users>");

    try {
      writeBinaryFile(usersFile, filename);
    } catch (IOException e) {
      // System.out.printf("Não foi possível salvar os usuários.");
      throw new InfraException("Não foi possível salvar os usuários.");
      // e.printStackTrace();
    }
  }
}
