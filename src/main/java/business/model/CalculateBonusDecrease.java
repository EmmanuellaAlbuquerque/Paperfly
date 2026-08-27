package business.model;

import java.util.ArrayList;

public class CalculateBonusDecrease implements CalculateBonus {

  public CalculateBonusDecrease() {

  }

  @Override
	public double CalculateBankOfHoursBonus(Employee employee) {
    ArrayList<Salary> salaries = employee.getSalaries();

    if (salaries.isEmpty() || !catchMissingHours(employee)) {
      return 0;
    }

    return calculatesPercentage(salaries.get(salaries.size() - 1));
  }

  private Boolean catchMissingHours(Employee employee) {
    return employee.getBankOfHours() < 0;
  }

  private double calculatesPercentage(Salary salary) {
    return salary.getPrice() * -0.10;
  }
}
