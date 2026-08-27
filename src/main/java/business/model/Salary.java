package business.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Salary implements Serializable {

	private static final long serialVersionUID = 1L;
	private double price;
	private int yearsOfWork;
	private Date effectiveDate;

	/** Vigência assumida como hoje, que é quando o salário é registrado. */
	public Salary(double price, int yearsOfWork) {
		this(price, yearsOfWork, today());
	}

	public Salary(double price, int yearsOfWork, Date effectiveDate) {
		this.price = price;
		this.yearsOfWork = yearsOfWork;
		this.effectiveDate = effectiveDate;
	}

	private static Date today() {
		LocalDate now = LocalDate.now();
		return new Date(now.getDayOfMonth(), now.getMonthValue(), now.getYear());
	}
  
	/**
	 * @return double return the price
	 */
	public double getPrice() {
			return price;
	}

	/**
	 * @param price the price to set
	 */
	public void setPrice(double price) {
			this.price = price;
	}

	/**
	 * @return int return the yearsOfWork
	 */
	public int getYearsOfWork() {
			return yearsOfWork;
	}

	/**
	 * @param yearsOfWork the yearsOfWork to set
	 */
	public void setYearsOfWork(int yearsOfWork) {
			this.yearsOfWork = yearsOfWork;
	}

	/**
	 * @return Date return the effectiveDate
	 */
	public Date getEffectiveDate() {
			return effectiveDate;
	}

	/**
	 * @param effectiveDate the effectiveDate to set
	 */
	public void setEffectiveDate(Date effectiveDate) {
			this.effectiveDate = effectiveDate;
	}

	@Override
  public String toString() {
    return ("Price: " + getPrice() + " YearsOfWork: " + getYearsOfWork()
      + " EffectiveDate: " + (effectiveDate == null ? "-" : effectiveDate.showDate()));
  }
}
