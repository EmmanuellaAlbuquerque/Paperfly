package business.control;

import java.util.TreeSet;

import business.model.Employee;

/**
 * Instantâneo da coleção de empregados.
 *
 * A cópia é feita aqui, na entrada e na saída: antes o memento guardava a
 * própria referência recebida, e só não vazava porque o chamador lembrava de
 * copiar. Um Memento que depende da disciplina de quem o cria não é um
 * instantâneo.
 *
 * A cópia é rasa — os Employee são compartilhados. Basta para o uso atual,
 * porque cada comando recarrega os empregados do banco e trabalha sobre
 * instâncias novas.
 */
public class EmployeesMemento {
  protected TreeSet<Employee> employeesState;

  public EmployeesMemento(TreeSet<Employee> employees) {
    employeesState = new TreeSet<Employee>(employees);
  }

  public TreeSet<Employee> getSavedEmployeesCollection() {
	  return new TreeSet<Employee>(employeesState);
  }
}
