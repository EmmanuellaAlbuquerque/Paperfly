package api;

import java.util.ArrayList;
import java.util.List;

import business.control.CompanyFacade;
import business.control.EmployeeController;
import business.model.CalculateBonus;
import business.model.CalculateBonusDecrease;
import business.model.CalculateBonusIncrease;
import business.model.Date;
import business.model.DividedVacationBuilder;
import business.model.Employee;
import business.model.Salary;
import business.model.UnifiedVacationBuilder;
import business.model.Vacation;
import business.model.VacationDirector;
import business.model.User;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import util.DateFormatException;
import util.HandleUserValidation;
import util.UserLoginException;
import util.UserPasswordException;

/**
 * API HTTP sobre o CompanyFacade.
 *
 * O Facade já era a fronteira do sistema, então as rotas são finas: validam a
 * entrada, chamam o Facade e traduzem para DTO. Nenhuma regra de negócio mora
 * aqui.
 *
 * Toda chamada passa por um lock: os controllers guardam TreeSet mutáveis em
 * memória, que não são thread-safe, e o servidor atende em várias threads.
 * É a solução correta para uma instância só, e o gargalo que precisaria sumir
 * antes de rodar mais de uma.
 */
public class PaperflyApi {

  private final CompanyFacade facade = CompanyFacade.getInstance();
  private final EmployeeController employees = new EmployeeController();
  private final Sessions sessions = new Sessions();
  private final Object lock = new Object();

  public static void main(String[] args) {
    int port = args.length > 0 ? Integer.parseInt(args[0]) : port();
    new PaperflyApi().start(port);
  }

  private static int port() {
    String fromEnv = System.getenv("PORT");
    return fromEnv == null ? 7070 : Integer.parseInt(fromEnv);
  }

  public Javalin start(int port) {
    Javalin app = Javalin.create(config -> config.showJavalinBanner = false);

    app.get("/api/health", ctx -> ctx.json(java.util.Map.of("status", "ok")));

    app.post("/api/login", this::login);
    app.post("/api/logout", this::logout);

    app.get("/api/users", this::listUsers);
    app.post("/api/users", this::createUser);
    app.delete("/api/users/{login}", this::deleteUser);
    app.post("/api/users/{login}/salaries", this::addSalary);

    app.get("/api/employees", this::listEmployees);
    app.post("/api/employees", this::createEmployee);
    app.get("/api/employees/{id}", this::getEmployee);
    app.post("/api/employees/{id}/salaries", this::addEmployeeSalary);
    app.put("/api/employees/{id}", this::updateEmployee);
    app.put("/api/employees/{id}/vacation", this::setVacation);

    app.exception(IllegalArgumentException.class, (e, ctx) ->
      ctx.status(HttpStatus.BAD_REQUEST).json(new Dtos.ErrorResponse(e.getMessage())));

    return app.start(port);
  }

  // ---------------------------------------------------------------- sessão

  private void login(Context ctx) {
    Dtos.LoginRequest request = ctx.bodyAsClass(Dtos.LoginRequest.class);

    if (request.login() == null || request.password() == null) {
      throw new IllegalArgumentException("login e password são obrigatórios.");
    }

    synchronized (lock) {
      if (!facade.authenticate(request.login(), request.password())) {
        // Mesma resposta para login inexistente e senha errada, para a API não
        // virar um oráculo de quais logins existem.
        ctx.status(HttpStatus.UNAUTHORIZED).json(new Dtos.ErrorResponse("Login ou senha inválidos."));
        return;
      }
      ctx.json(new Dtos.TokenResponse(sessions.open(request.login()), request.login()));
    }
  }

  private void logout(Context ctx) {
    sessions.close(bearer(ctx));
    ctx.status(HttpStatus.NO_CONTENT);
  }

  private String bearer(Context ctx) {
    String header = ctx.header("Authorization");
    return header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
  }

  /** @return false quando já respondeu 401; o handler deve parar. */
  private boolean authorized(Context ctx) {
    // Mesma regra do LoginForm: com a base vazia não existe credencial
    // possível, e exigir token trancaria a API para fora de si mesma. Vale
    // só enquanto não houver nenhum usuário cadastrado.
    if (!facade.hasRegisteredUsers()) {
      return true;
    }

    if (sessions.loginOf(bearer(ctx)) != null) {
      return true;
    }
    ctx.status(HttpStatus.UNAUTHORIZED).json(new Dtos.ErrorResponse("Autenticação obrigatória."));
    return false;
  }

  // ---------------------------------------------------------------- usuários

  private void listUsers(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    synchronized (lock) {
      List<Dtos.UserDto> result = new ArrayList<Dtos.UserDto>();
      for (User user : facade.getUsers()) {
        result.add(Dtos.of(user));
      }
      ctx.json(result);
    }
  }

  private void createUser(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    Dtos.NewUserRequest request = ctx.bodyAsClass(Dtos.NewUserRequest.class);
    Date birthDate = date(request.day(), request.month(), request.year());

    // Valida antes de chamar o Facade: no console o re-prompt cobre isso, mas
    // aqui a resposta precisa dizer o que está errado.
    try {
      HandleUserValidation.verifyLogin(request.login());
      HandleUserValidation.verifyPassword(request.password());
      HandleUserValidation.verifyDate(birthDate);
    } catch (UserLoginException | UserPasswordException | DateFormatException e) {
      throw new IllegalArgumentException(e.getMessage().trim());
    } catch (NullPointerException e) {
      throw new IllegalArgumentException("login, password e data de nascimento são obrigatórios.");
    }

    synchronized (lock) {
      if (facade.findUser(request.login()) != null) {
        ctx.status(HttpStatus.CONFLICT).json(new Dtos.ErrorResponse("Login já cadastrado."));
        return;
      }

      String[] param = { request.login(), request.password(),
        String.valueOf(birthDate.getDay()), String.valueOf(birthDate.getMonth()),
        String.valueOf(birthDate.getYear()) };

      if (!facade.addUsers(param)) {
        ctx.status(HttpStatus.BAD_REQUEST).json(new Dtos.ErrorResponse("Usuário não criado."));
        return;
      }
      ctx.status(HttpStatus.CREATED).json(Dtos.of(facade.findUser(request.login())));
    }
  }

  private void deleteUser(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    synchronized (lock) {
      if (!facade.removeUsers(ctx.pathParam("login"))) {
        ctx.status(HttpStatus.NOT_FOUND).json(new Dtos.ErrorResponse("Usuário não existe."));
        return;
      }
      ctx.status(HttpStatus.NO_CONTENT);
    }
  }

  private void addSalary(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    Dtos.NewSalaryRequest request = ctx.bodyAsClass(Dtos.NewSalaryRequest.class);
    if (request.price() == null || request.price() <= 0 || request.yearsOfWork() == null) {
      throw new IllegalArgumentException("price deve ser maior que zero e yearsOfWork é obrigatório.");
    }

    synchronized (lock) {
      String login = ctx.pathParam("login");
      if (!facade.registerNewSalary(login, new Salary(request.price(), request.yearsOfWork()))) {
        ctx.status(HttpStatus.NOT_FOUND).json(new Dtos.ErrorResponse("Usuário não existe."));
        return;
      }
      ctx.status(HttpStatus.CREATED).json(Dtos.of(facade.findUser(login)));
    }
  }

  // -------------------------------------------------------------- empregados

  private void listEmployees(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    synchronized (lock) {
      String fullname = ctx.queryParam("fullname");
      List<Dtos.EmployeeDto> result = new ArrayList<Dtos.EmployeeDto>();

      for (Employee employee : employees.getEmployees()) {
        if (fullname == null || fullname.equals(employee.getFullname())) {
          result.add(Dtos.of(employee));
        }
      }
      ctx.json(result);
    }
  }

  private void getEmployee(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    synchronized (lock) {
      Employee employee = find(ctx.pathParam("id"));
      if (employee == null) {
        ctx.status(HttpStatus.NOT_FOUND).json(new Dtos.ErrorResponse("Empregado não encontrado."));
        return;
      }
      ctx.json(Dtos.of(employee));
    }
  }

  private void createEmployee(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    Dtos.NewEmployeeRequest request = ctx.bodyAsClass(Dtos.NewEmployeeRequest.class);
    Date birthDate = date(request.day(), request.month(), request.year());

    if (request.fullname() == null || request.fullname().isBlank()) {
      throw new IllegalArgumentException("fullname é obrigatório.");
    }

    try {
      HandleUserValidation.verifyPassword(request.password());
      HandleUserValidation.verifyDate(birthDate);
    } catch (UserPasswordException | DateFormatException e) {
      throw new IllegalArgumentException(e.getMessage().trim());
    } catch (NullPointerException e) {
      throw new IllegalArgumentException("password e data de nascimento são obrigatórios.");
    }

    Vacation vacation = buildVacation(request.kindVacation());
    String employeeId = view.EmployeeForm.generateRandomEmployeeID();

    synchronized (lock) {
      employees.add(vacation.getKindVacation(), employeeId, request.password(), birthDate,
        request.fullname(), request.address(), request.email(), request.phone());

      ctx.status(HttpStatus.CREATED).json(Dtos.of(find(employeeId)));
    }
  }

  /**
   * Empregados vivem em coleção própria, então POST /api/users/{login}/salaries
   * não os alcança. É aqui que se registra o salário base, sem o qual as
   * estratégias de bônus não têm sobre o que incidir.
   */
  private void addEmployeeSalary(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    Dtos.NewSalaryRequest request = ctx.bodyAsClass(Dtos.NewSalaryRequest.class);
    if (request.price() == null || request.price() <= 0 || request.yearsOfWork() == null) {
      throw new IllegalArgumentException("price deve ser maior que zero e yearsOfWork é obrigatório.");
    }

    synchronized (lock) {
      Employee stored = find(ctx.pathParam("id"));
      if (stored == null) {
        ctx.status(HttpStatus.NOT_FOUND).json(new Dtos.ErrorResponse("Empregado não encontrado."));
        return;
      }

      Employee employee = Employee.copyOf(stored);
      employee.getSalaries().add(new Salary(request.price(), request.yearsOfWork()));
      employees.update(employee);

      ctx.status(HttpStatus.CREATED).json(Dtos.of(find(employee.getLogin())));
    }
  }

  private void updateEmployee(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    Dtos.UpdateEmployeeRequest request = ctx.bodyAsClass(Dtos.UpdateEmployeeRequest.class);

    synchronized (lock) {
      Employee stored = find(ctx.pathParam("id"));
      if (stored == null) {
        ctx.status(HttpStatus.NOT_FOUND).json(new Dtos.ErrorResponse("Empregado não encontrado."));
        return;
      }

      Employee employee = Employee.copyOf(stored);
      if (request.address() != null) {
        employee.setAddress(request.address());
      }
      if (request.email() != null) {
        employee.setEmail(request.email());
      }
      if (request.phone() != null) {
        employee.setPhone(request.phone());
      }

      double bonus = 0;
      String strategyName = null;

      if (request.bankOfHours() != null) {
        employee.setBankOfHours(request.bankOfHours());

        // Mesma regra do console: a estratégia sai do sinal do saldo.
        CalculateBonus strategy = employee.getBankOfHours() >= 0
          ? new CalculateBonusIncrease()
          : new CalculateBonusDecrease();
        strategyName = strategy.getClass().getSimpleName();
        bonus = strategy.CalculateBankOfHoursBonus(employee);

        if (bonus != 0) {
          List<Salary> salaries = employee.getSalaries();
          Salary last = salaries.get(salaries.size() - 1);
          salaries.add(new Salary(last.getPrice() + bonus, last.getYearsOfWork() + 1));
        }
      }

      employees.update(employee);
      ctx.json(new Dtos.BonusResponse(strategyName, bonus, Dtos.of(find(employee.getLogin()))));
    }
  }

  private void setVacation(Context ctx) {
    if (!authorized(ctx)) {
      return;
    }

    Vacation vacation = buildVacation(ctx.bodyAsClass(Dtos.VacationRequest.class).kindVacation());

    synchronized (lock) {
      Employee stored = find(ctx.pathParam("id"));
      if (stored == null) {
        ctx.status(HttpStatus.NOT_FOUND).json(new Dtos.ErrorResponse("Empregado não encontrado."));
        return;
      }

      Employee employee = Employee.copyOf(stored);
      employee.setKindVacation(vacation.getKindVacation());
      employees.update(employee);

      ctx.json(Dtos.of(find(employee.getLogin())));
    }
  }

  // ------------------------------------------------------------------ apoio

  private Employee find(String employeeId) {
    return employees.returnEmployee(employeeId, employees.getEmployees());
  }

  private Vacation buildVacation(String kind) {
    if (!"Unificadas".equals(kind) && !"Divididas".equals(kind)) {
      throw new IllegalArgumentException("kindVacation deve ser \"Unificadas\" ou \"Divididas\".");
    }

    VacationDirector director = "Unificadas".equals(kind)
      ? new VacationDirector(new UnifiedVacationBuilder())
      : new VacationDirector(new DividedVacationBuilder());

    director.buildKindVacation();
    return director.getVacation();
  }

  private Date date(Integer day, Integer month, Integer year) {
    if (day == null || month == null || year == null) {
      throw new IllegalArgumentException("day, month e year são obrigatórios.");
    }
    return new Date(day, month, year);
  }
}
