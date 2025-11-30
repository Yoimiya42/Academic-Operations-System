package uk.ac.ucl.comp0010.exception;

/**
 * When invalid row is found in uploaded excel, throw this.
 */
public class InvalidRowException extends RuntimeException {
  public InvalidRowException(String message) {
    super(message);
  }
}
