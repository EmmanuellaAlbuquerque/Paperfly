package business.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import business.model.Date;
import business.model.Employee;
import util.NothingToUndoMementoException;

class MementoTest {

  private Employee employee(String id) {
    return new Employee("Unificadas", id, "senha1234", new Date(1, 2, 1990),
      "Nome " + id, "Rua " + id, id + "@x.com", "0000-0000");
  }

  private TreeSet<Employee> setOf(String... ids) {
    TreeSet<Employee> employees = new TreeSet<Employee>();
    for (String id : ids) {
      employees.add(employee(id));
    }
    return employees;
  }

  @Test
  @DisplayName("devolve o último estado guardado")
  void devolveOUltimoEstado() throws NothingToUndoMementoException {
    EmployeesControllerCareTaker careTaker = new EmployeesControllerCareTaker();
    careTaker.addMemento(new EmployeesMemento(setOf("AAA-1")));

    assertEquals(1, careTaker.getLastSavedState().getSavedEmployeesCollection().size());
  }

  @Test
  @DisplayName("desfaz na ordem inversa da gravação")
  void desfazEmOrdemLifo() throws NothingToUndoMementoException {
    EmployeesControllerCareTaker careTaker = new EmployeesControllerCareTaker();
    careTaker.addMemento(new EmployeesMemento(setOf("AAA-1")));
    careTaker.addMemento(new EmployeesMemento(setOf("AAA-1", "BBB-2")));
    careTaker.addMemento(new EmployeesMemento(setOf("AAA-1", "BBB-2", "CCC-3")));

    assertEquals(3, careTaker.getLastSavedState().getSavedEmployeesCollection().size());
    assertEquals(2, careTaker.getLastSavedState().getSavedEmployeesCollection().size());
    assertEquals(1, careTaker.getLastSavedState().getSavedEmployeesCollection().size());
  }

  @Test
  @DisplayName("cada undo consome um estado")
  void consomeOEstadoAoDesfazer() throws NothingToUndoMementoException {
    EmployeesControllerCareTaker careTaker = new EmployeesControllerCareTaker();
    careTaker.addMemento(new EmployeesMemento(setOf("AAA-1")));

    careTaker.getLastSavedState();

    assertThrows(NothingToUndoMementoException.class, careTaker::getLastSavedState);
  }

  @Test
  @DisplayName("sem nada guardado, avisa que não há o que desfazer")
  void reclamaQuandoVazio() {
    EmployeesControllerCareTaker careTaker = new EmployeesControllerCareTaker();

    NothingToUndoMementoException erro =
      assertThrows(NothingToUndoMementoException.class, careTaker::getLastSavedState);

    assertEquals("all possible undoes have been undone", erro.getMessage());
  }

  @Test
  @DisplayName("guardar um conjunto vazio é diferente de não guardar nada")
  void aceitaEstadoVazio() throws NothingToUndoMementoException {
    EmployeesControllerCareTaker careTaker = new EmployeesControllerCareTaker();
    careTaker.addMemento(new EmployeesMemento(new TreeSet<Employee>()));

    assertTrue(careTaker.getLastSavedState().getSavedEmployeesCollection().isEmpty());
  }

  @Test
  @DisplayName("alterar a coleção original não altera o instantâneo")
  void isolaDaColecaoDeOrigem() {
    TreeSet<Employee> original = setOf("AAA-1");
    EmployeesMemento memento = new EmployeesMemento(original);

    original.add(employee("BBB-2"));

    assertEquals(1, memento.getSavedEmployeesCollection().size());
  }

  @Test
  @DisplayName("alterar o que o instantâneo devolveu não altera o instantâneo")
  void isolaDaColecaoDevolvida() {
    EmployeesMemento memento = new EmployeesMemento(setOf("AAA-1"));

    memento.getSavedEmployeesCollection().add(employee("BBB-2"));

    assertEquals(1, memento.getSavedEmployeesCollection().size());
  }
}
