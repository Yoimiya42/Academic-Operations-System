package uk.ac.ucl.comp0010.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.RegistrationRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;

/**
 * Registration Service.
 * <ul>
 *   <li>Add a registration for a student on a module</li>
 *   <li>Unregister a student on a module</li>
 *   <li>Check a student's all registrations</li>
 *   <li>Check a module's all registered students</li>
 * </ul>
 *
 * @author WaiWai
 */
@Service
public class RegistrationService {

  @Autowired
  private StudentRepository studentRepository;

  @Autowired
  private ModuleRepository moduleRepository;

  @Autowired
  private RegistrationRepository registrationRepository;

  /**
   * Add a registration for a student on a module.
   *
   * @param userName   the student's username
   * @param moduleCode the module code
   */
  @Transactional
  public void addRegistration(String userName, String moduleCode) {
    Student student = studentRepository.findByUserName(userName)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.STUDENT_NOT_FOUND,
            "Student " + userName + " not found."));

    Module module = moduleRepository.findByCode(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.MODULE_NOT_FOUND,
            "Module " + moduleCode + " not found."));

    for (Registration existingRegistration : student.getRegistrations()) {
      boolean sameModule =
          existingRegistration.getModule().getCode().equals(moduleCode);
      boolean sameUser =
          existingRegistration.getStudent().getUserName().equals(userName);

      if (sameModule && sameUser) {
        throw new ResourceAlreadyExistsException(ResultCode.RESOURCE_ALREADY_EXISTS,
            "Registration for " + userName + " on module "
                + module.getName() + " already exists");
      }
    }

    student.registerModule(module, LocalDate.now(), "A");
  }

  /**
   * Delete a registration by student username and module code.
   *
   * @param userName   the student's username
   * @param moduleCode the module code
   */
  @Transactional
  public void deleteRegistration(String userName, String moduleCode) {
    Student student = studentRepository.findByUserName(userName)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.STUDENT_NOT_FOUND,
            "Student " + userName + " not found."));

    Module module = moduleRepository.findByCode(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.MODULE_NOT_FOUND,
            "Module " + moduleCode + " not found."));

    if (student.getRegistrations().size() == 0) {
      throw new ResourceNotFoundException(ResultCode.REGISTRATION_NOT_FOUND,
          "Empty registration for the student");
    }
    for (Registration registration : student.getRegistrations()) {
      if (registration.getModule().getCode().equals(moduleCode)) {
        student.removeRegistration(registration);
        return;
      }
    }
    throw new ResourceNotFoundException(ResultCode.REGISTRATION_NOT_FOUND,
        "Registration not found for " + userName
            + " on moduleCode " + moduleCode);
  }

  /**
   * Get all registrations of a student.
   *
   * @param userName the student's username
   * @return set of registrations
   */
  @Transactional
  public Set<Registration> getStudentRegistrations(String userName) {
    Student student = studentRepository.findByUserName(userName)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.STUDENT_NOT_FOUND,
            "Student not found with userName: " + userName));

    return new HashSet<>(registrationRepository.findAllByStudentId(student.getId()));
  }

  /**
   * Get all registrations of a module.
   *
   * @param moduleCode the module code
   * @return set of registrations
   */
  @Transactional
  public Set<Registration> getModuleRegistrations(String moduleCode) {
    Module module = moduleRepository.findByCode(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.MODULE_NOT_FOUND,
            "Module not found with moduleCode: " + moduleCode));

    return new HashSet<>(registrationRepository.findAllByModuleCode(moduleCode));
  }
}
