package uk.ac.ucl.comp0010.exception;

import static java.util.stream.Collectors.joining;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import uk.ac.ucl.comp0010.common.Result;
import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Global Exception Handler.
 * ControllerAdvice this class will intercept exceptions thrown by all Controllers.
 *
 * @author Tianyi, Fangming Luan
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

  /** Handles all custom {@link BusinessException} types thrown by the application.
   *
   * @return a consistent {@link Result} response with the mapped HTTP status.
   */
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<Result<Void>> handleBusinessException(BusinessException ex,
      WebRequest request) {
    log.warn("Business exception: {}", ex.getMessage());
    return ResponseEntity.status(ex.getHttpStatus())
        .body(Result.failure(ex.getResultCode(), ex.getMessage()));
  }

  /**
   * Catches HttpMessageNotReadableException.
   *
   * @return A 400 Bad Request response.
   */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Result<Void>> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Result.failure(ResultCode.BAD_REQUEST, "Request body is missing or malformed"));
  }


  /**
   * Catches IllegalArgumentException.
   *
   * @return A 400 Bad Request response.
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Result<Void>> handleIllegalArgument(
          IllegalArgumentException ex, WebRequest request) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Result.failure(ResultCode.BAD_REQUEST, ex.getMessage()));
  }

  /**
   * Handles validation errors raised by {@link jakarta.validation.Valid} annotated payloads.
   *
   * @return a 400 Bad Request response with all validation messages concatenated.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Result<Void>> handleValidationException(
      MethodArgumentNotValidException ex) {
    String message = ex.getBindingResult().getFieldErrors().stream()
        .map(FieldError::getDefaultMessage)
        .collect(joining("; "));
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Result.failure(ResultCode.VALIDATION_ERROR, message));
  }

  /**
   * Handles cases where a required RequestParam is missing from the request.
   *
   * @return a 400 Bad Request response with an error code and message indicating
   *          which parameter is missing
   */
  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<Result<Void>> handleMissingParams(
      MissingServletRequestParameterException ex) {
    String message = "Missing required parameter: " + ex.getParameterName();
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Result.failure(ResultCode.BAD_REQUEST, message));
  }

  /**
   * Catches all unhandled Exception types as a fallback mechanism.
   *
   * @return A ResponseEntity containing the INTERNAL_SERVER_ERROR (500)
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Result<Void>> handleUnexpectedException(Exception ex, WebRequest request) {
    log.error("Unexpected exception: ", ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Result.failure(ResultCode.INTERNAL_SERVER_ERROR));
  }

  /**
   * Handles JPA entity or Spring Data REST resource not found exceptions.
   *
   * @param ex the exception instance
   * @return a {@link ResponseEntity} with HTTP 404 Not Found status
   */
  @ExceptionHandler({
      EntityNotFoundException.class,
      org.springframework.data.rest.webmvc.ResourceNotFoundException.class
  })
  public ResponseEntity<Result<Void>> handleNotFound(Exception ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(Result.failure(ResultCode.NOT_FOUND, "Resource not found (ID does not exist)"));
  }
}