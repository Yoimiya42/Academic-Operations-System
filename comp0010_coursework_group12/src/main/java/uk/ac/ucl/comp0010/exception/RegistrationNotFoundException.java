package uk.ac.ucl.comp0010.exception;

/**
 * When registration not found when trying to delete one, throw this exception.
 */
public class RegistrationNotFoundException extends RuntimeException {
  public RegistrationNotFoundException(String message) {
    super(message);
  }
}
