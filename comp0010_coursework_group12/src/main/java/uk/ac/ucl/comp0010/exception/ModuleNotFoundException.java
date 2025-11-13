package uk.ac.ucl.comp0010.exception;

/**
 * When module not found, throw this exception.
 */
public class ModuleNotFoundException extends RuntimeException {
  public ModuleNotFoundException(String message) {
    super(message);
  }
}
