package uk.ac.ucl.comp0010.exception;

import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Exception thrown when a requested resource (e.g., Student, Module, Grade)
 * cannot be found.
 *
 * @author Fangming Luan
 */

public class ResourceNotFoundException extends BusinessException {

  public ResourceNotFoundException(ResultCode resultCode) {
    super(resultCode);
  }

  public ResourceNotFoundException(ResultCode resultCode, String message) {
    super(resultCode, message);
  }
}
