package uk.ac.ucl.comp0010.exception;

/**
 * When student not found, throw this exception.
 */
public class StudentNotFoundException extends RuntimeException {
  public StudentNotFoundException(String message) {
    super(message);
  }
}
