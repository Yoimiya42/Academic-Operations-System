package uk.ac.ucl.comp0010.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

/**
 * Global Exception Handler.
 *
 * @ControllerAdvice this class will intercept exceptions thrown by all Controllers.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Catches UsernameAlreadyExistsException.
   * Your TDD test (testCreateStudent_FailsWhenUsernameAlreadyExists) will cover this.
   *
   * @return A 409 Conflict response.
   */
  @ExceptionHandler(UsernameAlreadyExistsException.class)
  public ResponseEntity<String> handleUsernameAlreadyExists(
      UsernameAlreadyExistsException ex, WebRequest request) {
    return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT); // 409
  }


  /**
   * Catches IllegalArgumentException.
   * Your *new* TDD tests (see below) will cover this.
   *
   * @return A 400 Bad Request response.
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<String> handleIllegalArgument(
      IllegalArgumentException ex, WebRequest request) {
    // 400 Bad Request is the standard response for "client parameter error"
    return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST); // 400
  }
}