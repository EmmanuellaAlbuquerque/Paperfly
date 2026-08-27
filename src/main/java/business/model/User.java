package business.model;

import java.io.Serializable;
import java.util.ArrayList;

public class User implements Serializable, Comparable<User>, IUser {

  private static final long serialVersionUID = 1L;
  private String login;
  private String password;
  private Date birthDate;
  private ArrayList<Salary> salaries = new ArrayList<Salary>();
  private String kindVacation;

  public User(String kindVacation, String login, String password, Date birthDate) {
    this.login = login;
    this.password = password;
    this.birthDate = birthDate;
    this.kindVacation = kindVacation;
  }

  /**
   * @return String return the login
   */
  public String getLogin() {
    return login;
  }

  /**
   * @param login the login to set
   */
  public void setLogin(String login) {
    this.login = login;
  }

  /**
   * @return String return the password
   */
  public String getPassword() {
    return password;
  }

  /**
   * @param password the password to set
   */
  public void setPassword(String password) {
    this.password = password;
  }

  /**
   * @return Date return the birthDate
   */
  public Date getBirthDate() {
    return birthDate;
  }

  /**
   * @param birthDate the birthDate to set
   */
  public void setBirthDate(Date birthDate) {
    this.birthDate = birthDate;
  }

  /**
   * @return String return the kindVacation
   */
  public String getKindVacation() {
    return kindVacation;
  }

  /**
   * @param kindVacation the kindVacation to set
   */
  public void setKindVacation(String kindVacation) {
    this.kindVacation = kindVacation;
  }

  /**
   * Confere a senha informada contra a armazenada. Existe como metodo do
   * modelo para que a troca por hash altere um lugar so.
   */
  public Boolean matchesPassword(String rawPassword) {
    return password != null && password.equals(rawPassword);
  }

  public int compareTo(User user) {
    return this.login.compareToIgnoreCase(user.getLogin());
  }

  @Override
  public String toString() {
    return ("Login: " + getLogin() + " Password: " + getPassword() + " Birth date: " + getBirthDate().showDate()
        + " Vacation: " + getKindVacation() + " Salary: " + getSalaries());
  }

  /**
   * @return ArrayList<Salary> return the salaries
   */
  public ArrayList<Salary> getSalaries() {
    return salaries;
  }

  /**
   * @param salaries the salaries to set
   */
  public void setSalaries(ArrayList<Salary> salaries) {
    this.salaries = salaries;
  }

 
}
