package uk.ac.ucl.comp0010.exception;

import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Base class for all business exceptions in the application.
 * Each exception captures a {@link ResultCode} representing the business error.
 * This allows the global exception handler to translate thrown exceptions into
 * consistent API responses.
 */
public abstract class BusinessException extends RuntimeException {
  private final ResultCode resultCode;

  public BusinessException(ResultCode resultCode, String message) {
    super(message);
    this.resultCode = resultCode;
  }

  public BusinessException(ResultCode resultCode) {
    super(resultCode.getMessage());
    this.resultCode = resultCode;
  }

  public ResultCode getResultCode() {
    return resultCode;
  }
}
