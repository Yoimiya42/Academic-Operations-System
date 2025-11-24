package uk.ac.ucl.comp0010.exception;

import uk.ac.ucl.comp0010.enums.ResultCode;

public abstract class BusinessException extends RuntimeException {
  private final ResultCode resultCode;

  public BusinessException(ResultCode resultCode) {
    super(resultCode.getMessage());
    this.resultCode = resultCode;
  }

  public ResultCode getResultCode() {
    return resultCode;
  }
}
