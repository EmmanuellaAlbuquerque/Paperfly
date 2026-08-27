package business.model;

import java.util.ArrayList;

public class Employee extends User {

	private static final long serialVersionUID = 1L;
	private String fullname;
	private String address;
	private String email;
	private String phone;
	/** Saldo do banco de horas: positivo e hora extra, negativo e hora devida. */
	private int bankOfHours;

	public Employee(String kindVacation, String employeeId, String password, Date birthDate, String fullname, String address, String email, String phone) {
		super(kindVacation, employeeId, password, birthDate);
		this.fullname = fullname;
		this.address = address;
		this.email = email;
		this.phone = phone;
	}

	/**
	 * Copia um empregado já persistido preservando o hash da senha — passar
	 * getPassword() ao construtor trataria o hash como senha em claro e o
	 * re-hashearia. É fábrica estática, e não construtor, porque copiar campo a
	 * campo dentro de um construtor caracteriza 'this' escape para o compilador.
	 */
	public static Employee copyOf(Employee other) {
		Employee copy = new Employee(other.getKindVacation(), other.getLogin(), null,
			other.getBirthDate(), other.getFullname(), other.getAddress(),
			other.getEmail(), other.getPhone());

		copy.setPasswordHash(other.getPassword());
		copy.setSalaries(new ArrayList<Salary>(other.getSalaries()));
		copy.setBankOfHours(other.getBankOfHours());
		return copy;
	}

	/**
	 * @return String return the fullname
	 */
	public String getFullname() {
			return fullname;
	}

	/**
	 * @param fullname the fullname to set
	 */
	public void setFullname(String fullname) {
			this.fullname = fullname;
	}

	/**
	 * @return String return the address
	 */
	public String getAddress() {
			return address;
	}

	/**
	 * @param address the address to set
	 */
	public void setAddress(String address) {
			this.address = address;
	}

	/**
	 * @return String return the email
	 */
	public String getEmail() {
			return email;
	}

	/**
	 * @param email the email to set
	 */
	public void setEmail(String email) {
			this.email = email;
	}

	/**
	 * @return String return the phone
	 */
	public String getPhone() {
			return phone;
	}

	/**
	 * @param phone the phone to set
	 */
	public void setPhone(String phone) {
			this.phone = phone;
	}

	/**
	 * @return int return the bankOfHours
	 */
	public int getBankOfHours() {
			return bankOfHours;
	}

	/**
	 * @param bankOfHours the bankOfHours to set
	 */
	public void setBankOfHours(int bankOfHours) {
			this.bankOfHours = bankOfHours;
	}

	@Override
  public String toString() {
		return ("Login: " + getLogin() 
		+ " Birth date: " 
		+ getBirthDate().showDate() 
		+ " Fullname: " 
		+ getFullname() 
		+ " Address: " 
		+ getAddress()
		+ " Email: " 
		+ getEmail()
		+ " Phone: " 
		+ getPhone() 
		+ " Vacation: "
		+ getKindVacation()
		+ " Bank of hours: "
		+ getBankOfHours()
		+ " Salary: " 
		+ getSalaries());
	}

	/**
	 * Sobrescreve Comparable<User>.compareTo, que e o metodo que o TreeSet
	 * realmente invoca. A anotacao @Override existe para que o compilador
	 * reprove qualquer tentativa de trocar o parametro por Employee, que
	 * viraria sobrecarga e voltaria a ser ignorada pela colecao.
	 */
	@Override
	public int compareTo(User user) {
    return getLogin().compareToIgnoreCase(user.getLogin());
	}
	
	public Boolean compareAll(Employee employee) {
    return getLogin().equals(employee.getLogin()) && getPassword().equals(employee.getPassword());
  }
}
