package util;

public class InfraException extends Exception {

	private static final long serialVersionUID = 1L;

  public InfraException() {
    super();
  }

  public InfraException(String message) {
    super(message);
  }

  public InfraException(String message, Throwable cause) {
    super(message, cause);
  }
}
