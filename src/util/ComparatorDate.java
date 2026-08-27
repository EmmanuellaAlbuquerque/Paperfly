package util;

import business.model.Date;
import business.model.User;
import java.util.Comparator;

public class ComparatorDate implements Comparator<User> {

	@Override
	public int compare(User user1, User user2) {
		Date birthDate1 = user1.getBirthDate();
		Date birthDate2 = user2.getBirthDate();

		// Ordem decrescente: a data de nascimento mais recente vem primeiro.
		int result = Integer.compare(birthDate2.getYear(), birthDate1.getYear());

		if (result == 0) {
			result = Integer.compare(birthDate2.getMonth(), birthDate1.getMonth());
		}

		if (result == 0) {
			result = Integer.compare(birthDate2.getDay(), birthDate1.getDay());
		}

		// Desempate por login. Sem ele o TreeSet trataria dois usuarios nascidos
		// na mesma data como o mesmo elemento e descartaria um deles.
		if (result == 0) {
			result = user1.getLogin().compareToIgnoreCase(user2.getLogin());
		}

		return result;
	}
}
