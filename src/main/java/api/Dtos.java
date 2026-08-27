package api;

import java.util.ArrayList;
import java.util.List;

import business.model.Employee;
import business.model.Salary;
import business.model.User;

/**
 * Objetos de transporte da API.
 *
 * Existem para que nenhuma resposta carregue o hash da senha: serializar
 * User/Employee direto exporia getPassword().
 */
public final class Dtos {

  private Dtos() {
  }

  public record LoginRequest(String login, String password) {
  }

  public record TokenResponse(String token, String login) {
  }

  public record ErrorResponse(String error) {
  }

  public record SalaryDto(double price, int yearsOfWork, String effectiveDate) {
  }

  public record UserDto(String login, String birthDate, String kindVacation, List<SalaryDto> salaries) {
  }

  public record EmployeeDto(String employeeId, String fullname, String address, String email,
                            String phone, String birthDate, String kindVacation,
                            int bankOfHours, List<SalaryDto> salaries) {
  }

  public record NewUserRequest(String login, String password, Integer day, Integer month, Integer year) {
  }

  public record NewSalaryRequest(Double price, Integer yearsOfWork) {
  }

  public record NewEmployeeRequest(String fullname, String password, String address, String email,
                                   String phone, Integer day, Integer month, Integer year,
                                   String kindVacation) {
  }

  public record UpdateEmployeeRequest(String address, String email, String phone, Integer bankOfHours) {
  }

  public record VacationRequest(String kindVacation) {
  }

  public record BonusResponse(String strategy, double bonus, EmployeeDto employee) {
  }

  static List<SalaryDto> salaries(List<Salary> salaries) {
    List<SalaryDto> result = new ArrayList<SalaryDto>();

    for (Salary salary : salaries) {
      result.add(new SalaryDto(salary.getPrice(), salary.getYearsOfWork(),
        salary.getEffectiveDate() == null ? null : salary.getEffectiveDate().showDate()));
    }
    return result;
  }

  static UserDto of(User user) {
    return new UserDto(user.getLogin(), user.getBirthDate().showDate(),
      user.getKindVacation(), salaries(user.getSalaries()));
  }

  static EmployeeDto of(Employee employee) {
    return new EmployeeDto(employee.getLogin(), employee.getFullname(), employee.getAddress(),
      employee.getEmail(), employee.getPhone(), employee.getBirthDate().showDate(),
      employee.getKindVacation(), employee.getBankOfHours(), salaries(employee.getSalaries()));
  }
}
