package business.control;

import java.util.ArrayList;
import java.util.TreeSet;

import business.model.Employee;
import business.model.Salary;

public class UpdateEmployeeCommand implements EmployeeCommand {
	private TreeSet<Employee> employees = new TreeSet<Employee>();
	private DBConnectionController<Employee> dbConnection;

  public UpdateEmployeeCommand(DBConnectionController<Employee> dbConnection) {
		this.dbConnection = dbConnection;
    setEmployees(dbConnection.loadFromDatabase("database-employee.bin"));
  }

	@Override
	public TreeSet<Employee> execute(Employee employee) {
    employees.forEach((value) -> {
      if (value.compareTo(employee) == 0) {
				value.setPasswordHash(employee.getPassword());
				value.setBirthDate(employee.getBirthDate());
				// value.setFullname(employee.getFullname());
				value.setAddress(employee.getAddress());
				value.setEmail(employee.getEmail());
				value.setPhone(employee.getPhone());
				// Copia defensiva: sem ela o Employee persistido compartilharia a
				// lista com o objeto recebido. Sem esta linha o bonus calculado
				// pelo Strategy (CalculateBonus*) nunca chegava ao arquivo.
				value.setSalaries(new ArrayList<Salary>(employee.getSalaries()));
				// Sem estas duas linhas "definir ferias" e o saldo do banco de horas
				// eram calculados e descartados na gravacao.
				value.setKindVacation(employee.getKindVacation());
				value.setBankOfHours(employee.getBankOfHours());
			}
		});
		
		dbConnection.saveInDatabase(employees, "database-employee.bin");
		return employees;
	}

	/**
	 * @return TreeSet<Employee> return the employees
	 */
	public TreeSet<Employee> getEmployees() {
		return employees;
}

	/**
	 * @param employees the employees to set
	 */
	public void setEmployees(TreeSet<Employee> employees) {
			this.employees = employees;
	}
}
