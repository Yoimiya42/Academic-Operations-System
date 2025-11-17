package uk.ac.ucl.comp0010.exception;

/**
 * Thrown when a student cannot be found.
 */
public class StudentNotFoundException extends RuntimeException {

  public StudentNotFoundException(String message) {
    super(message);
  }
}
