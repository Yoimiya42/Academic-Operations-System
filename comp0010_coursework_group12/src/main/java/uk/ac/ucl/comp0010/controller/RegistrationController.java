package uk.ac.ucl.comp0010.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.dto.RegistrationRequestDto;
import uk.ac.ucl.comp0010.dto.RegistrationResponseDto;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.service.RegistrationService;

/**
 * REST controller for managing user registrations.
 */
@RestController
@RequestMapping("/admin/registrations")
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
   * @param request RegistrationRequest entity with userName and moduleCode as params
   * @return HTTP 201 (Created) with an empty body
   */
  @PostMapping
  public ResponseEntity<Void> addRegistration(
      @RequestBody RegistrationRequestDto request) {

    registrationService.addRegistration(request.getUserName(), request.getModuleCode());
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  /**
   * Deletes an existing registration for the given user and module.
   *
   * @param request RegistrationRequest entity with userName and moduleCode as params
   * @return HTTP 204 (No Content) with an empty body
   */
  @DeleteMapping
  public ResponseEntity<Void> deleteRegistration(
      @RequestBody RegistrationRequestDto request) {

    registrationService.deleteRegistration(request.getUserName(), request.getModuleCode());
    return ResponseEntity.noContent().build();
  }

  /**
   * return the registered module by a student.
   *
   * @param userName the username
   * @return HTTP 204 (No Content) with an empty body
   */
  @GetMapping("/student/{userName}")
  public ResponseEntity<List<RegistrationResponseDto>> getStudentRegistrations(
      @PathVariable String userName) {

    Set<Registration> regs = registrationService.getStudentRegistrations(userName);

    List<RegistrationResponseDto> result = new ArrayList<>();
    for (Registration r : regs) {
      RegistrationResponseDto dto = new RegistrationResponseDto();
      dto.setUserName(r.getStudent().getUserName());
      dto.setModuleCode(r.getModule().getCode());
      result.add(dto);
    }

    return ResponseEntity.ok(result);
  }

  /**
   * return the registered student for a module.
   *
   * @param moduleCode the module code
   * @return HTTP 204 (No Content) with an empty body
   */
  @GetMapping("/module/{moduleCode}")
  public ResponseEntity<List<RegistrationResponseDto>> getModuleRegistrations(
      @PathVariable String moduleCode) {

    Set<Registration> regs = registrationService.getModuleRegistrations(moduleCode);

    List<RegistrationResponseDto> result = new ArrayList<>();
    for (Registration r : regs) {
      RegistrationResponseDto dto = new RegistrationResponseDto();
      dto.setUserName(r.getStudent().getUserName());
      dto.setModuleCode(r.getModule().getCode());
      result.add(dto);
    }

    return ResponseEntity.ok(result);
  }
}
