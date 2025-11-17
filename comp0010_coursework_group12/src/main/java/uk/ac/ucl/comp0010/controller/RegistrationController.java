package uk.ac.ucl.comp0010.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.service.RegistrationService;

/**
 * REST controller for managing user registrations.
 */
@RestController
@RequestMapping("/registrations")
public class RegistrationController {

  private final RegistrationService registrationService;

  /**
   * Creates a new {@code RegistrationController}.
   *
   * @param registrationService service used to manage registrations
   */
  public RegistrationController(RegistrationService registrationService) {
    this.registrationService = registrationService;
  }

  /**
   * Adds a new registration for the given user and module.
   *
   * @param userName   the user name
   * @param moduleCode the module code
   * @return HTTP 201 (Created) with an empty body
   */
  @PostMapping
  public ResponseEntity<Void> addRegistration(
      @RequestParam String userName,
      @RequestParam String moduleCode) {

    registrationService.addRegistration(userName, moduleCode);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  /**
   * Deletes an existing registration for the given user and module.
   *
   * @param userName   the user name
   * @param moduleCode the module code
   * @return HTTP 204 (No Content) with an empty body
   */
  @DeleteMapping
  public ResponseEntity<Void> deleteRegistration(
      @RequestParam String userName,
      @RequestParam String moduleCode) {

    registrationService.deleteRegistration(userName, moduleCode);
    return ResponseEntity.noContent().build();
  }
}
