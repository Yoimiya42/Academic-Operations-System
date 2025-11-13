package uk.ac.ucl.comp0010.exception;

/**
 * When registration already exists when trying to add one, throw this exception.
 */
public class RegistrationAlreadyExistsException extends RuntimeException {
  public RegistrationAlreadyExistsException(String message) {
    super(message);
  }
}
