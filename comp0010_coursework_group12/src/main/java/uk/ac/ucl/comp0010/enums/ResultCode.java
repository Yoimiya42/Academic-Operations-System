package uk.ac.ucl.comp0010.enums;

import lombok.Getter;

/**
 * Enumeration of business-level status code and default messages.
 * Status codes follow the convention:
 * <ul>
 *   <li>0 - success </li>
 *   <li>400xxx - client/business-related errors </li>
 *   <li>500xxx - server errors </li>
 * </ul>
 *
 * @author Fangming Luan
 */

@Getter
public enum ResultCode {

  SUCCESS(0, "success"),

  BAD_REQUEST(400000, "Bad Request"),

  VALIDATION_ERROR(400001, "Validation failed"),

  UNAUTHORIZED(401000, "Unauthorized"),

  FORBIDDEN(403000, "Forbidden"),

  RESOURCE_ALREADY_EXISTS(409000, "Resource already exists"),

  NOT_FOUND(404000, "Resource not found"),
  STUDENT_NOT_FOUND(404001, "Student not found"),
  MODULE_NOT_FOUND(404002, "Module not found"),
  GRADE_NOT_FOUND(404003, "Group not found"),
  REGISTRATION_NOT_FOUND(404004, "Registration not found"),

  USERNAME_ALREADY_EXISTS(400401, "User name already exists"),

  PASSWORD_INCORRECT(400402, "Password Incorrect"),

  INTERNAL_SERVER_ERROR(500000, "Internal Server Error"),

  ;

  private final int code;
  private final String message;

  ResultCode(int code, String message) {
    this.code = code;
    this.message = message;
  }

}
