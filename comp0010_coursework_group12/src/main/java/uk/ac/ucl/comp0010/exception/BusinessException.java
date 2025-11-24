package uk.ac.ucl.comp0010.exception;

import org.springframework.http.HttpStatus;
import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Base class for all business exceptions in the application.
 * Each exception captures a {@link ResultCode} representing the business error.
 * This allows the global exception handler to translate thrown exceptions into
 * consistent API responses.
 *
 * @author Fangming Luan
 */
public abstract class BusinessException extends RuntimeException {
  private final ResultCode resultCode;
  private final HttpStatus httpStatus;

  public BusinessException(ResultCode resultCode, String message, HttpStatus httpStatus) {
    super(message);
    this.resultCode = resultCode;
    this.httpStatus = httpStatus;
  }

  public BusinessException(ResultCode resultCode, HttpStatus httpStatus) {
    super(resultCode.getMessage());
    this.resultCode = resultCode;
    this.httpStatus = httpStatus;
  }

  public ResultCode getResultCode() {
    return resultCode;
  }

  public HttpStatus getHttpStatus() {
    return httpStatus;
  }
}
