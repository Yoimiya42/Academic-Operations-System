package uk.ac.ucl.comp0010.exception;

import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * When module not found, throw this exception.
 */
public class ModuleNotFoundException extends ResourceNotFoundException {
  public ModuleNotFoundException(String moduleCode) {
    super(ResultCode.MODULE_NOT_FOUND, "Module " + moduleCode + " not found.");
  }
}
