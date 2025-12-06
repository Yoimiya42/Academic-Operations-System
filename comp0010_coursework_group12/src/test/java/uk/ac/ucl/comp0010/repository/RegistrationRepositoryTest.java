package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.Student;

/**
 * Test for {@link RegistrationRepository}
 *
 * Assumptions:
 *  - Student.registerModule(Module, LocalDate, String) creates a Registration
 *    and attaches it to the student's registrations collection.
 *  - Saving the student with saveAndFlush cascades/persists the Registration.
 *
 * @author ChatGPT
 */
@DataJpaTest
class RegistrationRepositoryTest {

  @Autowired
  private RegistrationRepository registrationRepository;

  @Autowired
  private StudentRepository studentRepository;

  @Autowired
  private ModuleRepository moduleRepository;

  private Student student;
  private Student anotherStudent;
  private Module module;
  private Module anotherModule;

  @BeforeEach
  void setUp() {
    student = studentRepository.saveAndFlush(
        new Student(1L, "Alice", "Lidl", "Alice", "a@outlook.com"));
    anotherStudent = studentRepository.saveAndFlush(
        new Student(2L, "Green", "G", "Green", "g@outlook.com"));

    module = moduleRepository.saveAndFlush(
        new Module("Software Engineering", "COMP0010", true));
    anotherModule = moduleRepository.saveAndFlush(
        new Module("IDK", "COMP0050", false));
  }

  /**
   * Helper to create and persist a Registration for a student and module.
   * Because registerModule(...) doesn't return the Registration, we call it,
   * save the student so cascade persists the Registration, then fetch the persisted Registration.
   */
  private Registration persistRegistration(Student student, Module module, LocalDate date, String status) {
    // create relationship on the student side
    student.registerModule(module, date, status);
    // cascade/persist any new registrations
    studentRepository.saveAndFlush(student);

    Optional<Registration> maybe = registrationRepository.findByStudentIdAndModuleCode(student.getId(), module.getCode());
    return maybe.orElseThrow(() -> new IllegalStateException("Registration was not persisted"));
  }

  @Test
  void testFindByStudentIdAndModuleCode_returnsMatchingRegistration() {
    Registration reg = persistRegistration(student, module, LocalDate.now(), "ACTIVE");

    Optional<Registration> result = registrationRepository.findByStudentIdAndModuleCode(student.getId(), module.getCode());

    assertTrue(result.isPresent());
    assertEquals(reg.getId(), result.get().getId());
    assertEquals("ACTIVE", result.get().getStatus());
  }

  @Test
  void testFindAllByStudentId_returnsAllStudentRegistrations() {
    persistRegistration(student, module, LocalDate.now(), "ACTIVE");
    persistRegistration(student, anotherModule, LocalDate.now().minusDays(1), "PENDING");

    List<Registration> regs = registrationRepository.findAllByStudentId(student.getId());

    assertEquals(2, regs.size());
  }

  @Test
  void testFindAllByModuleCode_returnsAllRegistrationsForModule() {
    persistRegistration(student, module, LocalDate.now(), "ACTIVE");
    persistRegistration(anotherStudent, module, LocalDate.now(), "ACTIVE");

    List<Registration> regs = registrationRepository.findAllByModuleCode(module.getCode());

    assertEquals(2, regs.size());
  }

  @Test
  void testExistsByStudentIdAndModuleCode_detectsDuplicates() {
    persistRegistration(student, module, LocalDate.now(), "ACTIVE");

    boolean exists = registrationRepository.existsByStudentIdAndModuleCode(student.getId(), module.getCode());

    assertTrue(exists);
  }

  @Test
  void testRemoveRegistration_deletesTheRegistration() {
    Registration reg = persistRegistration(student, module, LocalDate.now(), "ACTIVE");

    // remove via the student side (as you indicated) then save the student so the removal cascades
    student.removeRegistration(reg);
    studentRepository.saveAndFlush(student);

    boolean exists = registrationRepository.existsByStudentIdAndModuleCode(student.getId(), module.getCode());
    assertFalse(exists, "Registration should have been removed");
  }
}
