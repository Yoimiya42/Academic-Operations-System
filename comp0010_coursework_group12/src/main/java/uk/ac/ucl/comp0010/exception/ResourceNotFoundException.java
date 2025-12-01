package uk.ac.ucl.comp0010.exception;

import org.springframework.http.HttpStatus;
import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Exception thrown when a requested resource (e.g., Student, Module, Grade)
 * cannot be found.
 *
 * @author Fangming Luan
 */

public class ResourceNotFoundException extends BusinessException {

  public ResourceNotFoundException(ResultCode resultCode, String message) {
    super(resultCode, message, HttpStatus.NOT_FOUND);
  }

  public ResourceNotFoundException(ResultCode resultCode) {
    super(resultCode, HttpStatus.NOT_FOUND);
  }

}
