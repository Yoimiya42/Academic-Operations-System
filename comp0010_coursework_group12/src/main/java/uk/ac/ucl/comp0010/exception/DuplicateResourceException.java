package uk.ac.ucl.comp0010.exception;

import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.http.HttpStatus;
import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Exception thrown when an attempt is made to create or update a resource
 * that violates a uniqueness constraint. For example, trying to create
 * a Grade for a student and module combination where one already exists.
 *
 * @author Fangming Luan
 */

public class DuplicateResourceException extends BusinessException {

  public DuplicateResourceException(ResultCode resultCode, String message) {
    super(resultCode, message, HttpStatus.CONFLICT);
  }

  public DuplicateResourceException(ResultCode resultCode) {
    super(resultCode, HttpStatus.CONFLICT);
  }


}
