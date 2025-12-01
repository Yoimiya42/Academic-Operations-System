package uk.ac.ucl.comp0010.dto;

/**
 * Data Transfer Object for Registration Entity, simply including userName and ModuleCode.
 *
 * @author Waiwai
 */

public class RegistrationResponseDto {
  private String userName;
  private String moduleCode;

  public String getUserName() {
    return this.userName;
  }

  public String getModuleCode() {
    return this.moduleCode;
  }

  public void setUserName(String newUserName) {
    this.userName = newUserName;
  }

  public void setModuleCode(String newModuleCode) {
    this.moduleCode = newModuleCode;
  }
}