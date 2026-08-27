package business.model;

import java.util.ArrayList;

public class CalculateBonusIncrease implements CalculateBonus {

  public CalculateBonusIncrease() {

  }

	@Override
	public double CalculateBankOfHoursBonus(Employee employee) {
    ArrayList<Salary> salaries = employee.getSalaries();

    if (salaries.isEmpty() || !catchOvertime(employee)) {
      return 0;
    }

    return calculatesPercentage(salaries.get(salaries.size() - 1));
  }

  private Boolean catchOvertime(Employee employee) {
    return employee.getBankOfHours() > 0;
  }

  private double calculatesPercentage(Salary salary) {
    return salary.getPrice() * 0.10;
  }
}
