package uk.ac.ucl.comp0010.exception;

/**
 * Exception thrown when a requested resource (e.g., Student, Module, Grade)
 * cannot be found.
 *
 * @author Fangming Luan
 */

public class ResourceNotFoundException extends RuntimeException {

  public ResourceNotFoundException(String message) {
    super(message);
  }
}
