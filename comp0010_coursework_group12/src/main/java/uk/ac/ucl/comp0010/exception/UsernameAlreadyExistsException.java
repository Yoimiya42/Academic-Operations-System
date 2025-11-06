package uk.ac.ucl.comp0010.exception;

/**
 * When username already exists, throw this exception.
 */
public class UsernameAlreadyExistsException extends RuntimeException {
  public UsernameAlreadyExistsException(String message) {
    super(message);
  }
}
