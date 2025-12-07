package uk.ac.ucl.comp0010.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.Student;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
public class StudentRepositoryTest {
  @Autowired
  private TestEntityManager entityManager;

  @Autowired
  private StudentRepository studentRepo;

  @Autowired
  private ModuleRepository moduleRepo;

  private Student testStudent;
  private Module testModule1;
  private Module testModule2;


  @BeforeEach
  void setUp() {
    // create test entity
    testStudent = new Student("James", "Wang", "jWang", "jw@outlook.com");
    // manually set id
    ReflectionTestUtils.setField(testStudent, "id", 1L);

    testModule1 = new Module("SWE", "COMP0010", false);
    testModule2 = new Module("Algebra3", "MATH0014", true);

    // save in h2 repo to get id
    studentRepo.saveAndFlush(testStudent);
    moduleRepo.saveAndFlush(testModule1);
    moduleRepo.saveAndFlush(testModule2);
  }

  @Test
  void testStudentPropertiesArePersistedCorrectly() {
    testStudent.setFirstName("Peter");
    testStudent.setLastName("Zhang");
    testStudent.setUserName("PeterZ");
    testStudent.setEmail("pz@outlook.com");

    ReflectionTestUtils.setField(testStudent, "id", 2L);

    studentRepo.saveAndFlush(testStudent);
    long studentId = testStudent.getId();
    entityManager.clear();


    Optional<Student> optionalStudent = studentRepo.findById(studentId);
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();
    //Student found = studentRepo.findById(studentId).get();

    // test all getters
    assertThat(found.getFirstName()).isEqualTo("Peter");
    assertThat(found.getLastName()).isEqualTo("Zhang");
    assertThat(found.getUserName()).isEqualTo("PeterZ");
    assertThat(found.getEmail()).isEqualTo("pz@outlook.com");
    assertThat(found.getId()).isEqualTo(studentId);
  }

  @Test
  void testModulePropertiesArePersistedCorrectly() {
    testModule1.setName("Logic");
    testModule1.setCode("COMP0009");
    testModule1.setMnc(false);

    moduleRepo.saveAndFlush(testModule1);
    String moduleCode = testModule1.getCode();
    entityManager.clear();


    Optional<Module> optionalModule = moduleRepo.findById(moduleCode);
    assertThat(optionalModule).isPresent();
    Module found = optionalModule.get();

    // test all getters
    assertThat(found.getName()).isEqualTo("Logic");
    assertThat(found.getCode()).isEqualTo("COMP0009");
    assertThat(found.getMnc()).isEqualTo(false);
  }

  @Test
  void testGradeModuleHelperMethodWorks() {

    // use helper method to add grade
    testStudent.addGrade(90, testModule2);
    studentRepo.saveAndFlush(testStudent);

    entityManager.clear();

    // use self-defined method to avoid lazy loading issues
    //Student found = studentRepo.findByIdWithGrades(testStudent.getId()).get();
    Optional<Student> optionalStudent = studentRepo.findByIdWithGrades(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();
    assertThat(found.getGrades()).hasSize(1);
    Grade grade = found.getGrades().iterator().next();

    // Should return grade when module matches
    assertThat(grade.getModule().getCode()).isEqualTo("MATH0014");
    assertThat(grade.getStudent()).isEqualTo(found);

    //  test helper
    assertThat(found.getGrade(testModule2)).isEqualTo(grade);

    assertThat(found.getGrade(testModule1)).isNull();


  }

  @Test
  void testDeletingStudentCascadesDeletesGrades() {
    testStudent.addGrade(90, testModule1);
    studentRepo.saveAndFlush(testStudent);

    //Student found = studentRepo.findByIdWithGrades(testStudent.getId()).get();
    Optional<Student> optionalStudent = studentRepo.findByIdWithGrades(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();
    long gradeId = found.getGrades().iterator().next().getId();

    // Delete student
    studentRepo.delete(found);
    studentRepo.flush();
    entityManager.clear();

    // Assert grade has been deleted
    assertThat(entityManager.find(Grade.class, gradeId)).isNull();
  }

  @Test
  void testOrphanRemovalOnGrade() {
    // add a grade and save
    testStudent.addGrade(90, testModule1);
    studentRepo.saveAndFlush(testStudent);

    //Student student = studentRepo.findByIdWithGrades(testStudent.getId()).get();
    Optional<Student> optionalStudent = studentRepo.findByIdWithGrades(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student student = optionalStudent.get();

    assertThat(student.getGrades()).hasSize(1);
    Grade grade = student.getGrades().iterator().next();
    long gradeId = grade.getId();

    // remove by helper method
    student.removeGrade(grade);

    studentRepo.saveAndFlush(student);
    entityManager.clear();

    //assertThat(studentRepo.findByIdWithGrades(testStudent.getId()).get().getGrades()).isEmpty();
    Optional<Student> anotherOptionalStudent = studentRepo.findByIdWithGrades(testStudent.getId());
    assertThat(anotherOptionalStudent).isPresent();
    Set<Grade> studentGrades = anotherOptionalStudent.get().getGrades();
    assertThat(studentGrades.isEmpty());
    assertThat(entityManager.find(Grade.class, gradeId)).isNull();
  }

  @Test
  void testUpdateGradeScoreIsPersisted() {
    testStudent.addGrade(90, testModule1);
    studentRepo.saveAndFlush(testStudent);
    entityManager.clear();

    Optional<Student> optionalStudent = studentRepo.findByIdWithGrades(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();

    // Use helper method to find grade
    Grade gradeToUpdate = found.getGrade(testModule1);
    assertThat(gradeToUpdate).isNotNull();

    gradeToUpdate.setScore(95);

    studentRepo.saveAndFlush(found);
    entityManager.clear();

    Optional<Student> anotherOptionalStudent = studentRepo.findByIdWithGrades(testStudent.getId());
    assertThat(anotherOptionalStudent).isPresent();
    Student updated = optionalStudent.get();
    Grade updatedGrade = updated.getGrade(testModule1);


    assertThat(updatedGrade.getScore()).isEqualTo(95);
  }

  @Test
  void testRegisterModuleHelperMethodWorks() {
    // use helper method to register module
    testStudent.registerModule(testModule1, LocalDate.now(), "REGISTERED");
    studentRepo.saveAndFlush(testStudent);


    entityManager.clear();

    // use self-defined method to avoid lazy loading issues
    //Student found = studentRepo.findByIdWithRegistrations(testStudent.getId()).get();
    Optional<Student> optionalStudent = studentRepo.findByIdWithRegistrations(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();

    assertThat(found.getRegistrations()).hasSize(1);
    Registration reg = found.getRegistrations().iterator().next();


    assertThat(reg.getModule().getCode()).isEqualTo("COMP0010");
    assertThat(reg.getStudent()).isEqualTo(found);
  }

  @Test
  void testDeletingStudentCascadesDeletesRegistrations() {
    testStudent.registerModule(testModule1, LocalDate.now(), "REGISTERED");
    studentRepo.saveAndFlush(testStudent);

    //Student found = studentRepo.findByIdWithRegistrations(testStudent.getId()).get();
    Optional<Student> optionalStudent = studentRepo.findByIdWithRegistrations(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();
    long regId = found.getRegistrations().iterator().next().getId();

    // Delete student
    studentRepo.delete(found);
    studentRepo.flush();
    entityManager.clear();

    // assert registration has been deleted
    assertThat(entityManager.find(Registration.class, regId)).isNull();
    assertThat(entityManager.find(Student.class, testStudent.getId())).isNull();
  }

  @Test
  void testOrphanRemovalOnRegistration() {
    // add a grade and save
    testStudent.registerModule(testModule2, LocalDate.now(), "REGISTERED");
    studentRepo.saveAndFlush(testStudent);

    //Student student = studentRepo.findByIdWithRegistrations(testStudent.getId()).get();
    Optional<Student> optionalStudent = studentRepo.findByIdWithGrades(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student student = optionalStudent.get();

    assertThat(student.getRegistrations()).hasSize(1);
    Registration reg = student.getRegistrations().iterator().next();
    long regId = reg.getId();

    // remove by helper method
    student.removeRegistration(reg);

    studentRepo.saveAndFlush(student);
    entityManager.clear();;

    //assertThat(studentRepo.findByIdWithRegistrations(testStudent.getId()).get().getRegistrations()).isEmpty();
    Optional<Student> anotherOptionalStudent = studentRepo.findByIdWithRegistrations(testStudent.getId());
    assertThat(anotherOptionalStudent).isPresent();
    Set<Registration> studentRegistrations = anotherOptionalStudent.get().getRegistrations();
    assertThat(studentRegistrations.isEmpty());

    assertThat(entityManager.find(Registration.class, regId)).isNull();
  }

  @Test
  void testUpdateRegistrationStatus() {

    LocalDate initialDate = LocalDate.now().minusDays(10);
    testStudent.registerModule(testModule1, initialDate, "REGISTERED");
    studentRepo.saveAndFlush(testStudent);
    entityManager.clear();

    Student foundStudent = studentRepo.findByIdWithRegistrations(testStudent.getId()).get();
    Registration regToUpdate = foundStudent.getRegistrations().iterator().next();

    regToUpdate.setStatus("COMPLETED");

    studentRepo.saveAndFlush(foundStudent);
    entityManager.clear();

    Student updatedStudent = studentRepo.findByIdWithRegistrations(testStudent.getId()).get();
    Registration updatedReg = updatedStudent.getRegistrations().iterator().next();

    assertThat(updatedReg.getStatus()).isEqualTo("COMPLETED");

    assertThat(updatedReg.getRegistrationDate()).isEqualTo(initialDate);
  }

  @Test
  void testStudentCannotAddDuplicateGradesForSameModule() {
    // add a grade and save
    testStudent.addGrade(90, testModule1);
    studentRepo.saveAndFlush(testStudent);
    entityManager.clear();

    // try to add another grade for same module
    //Student found = studentRepo.findByIdWithGrades(testStudent.getId()).get();
    Optional<Student> optionalStudent = studentRepo.findByIdWithGrades(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();
    found.addGrade(80, testModule1);

    assertThrows(DataIntegrityViolationException.class, () -> {
      studentRepo.saveAndFlush(found);
    });
  }

  @Test
  void testStudentCannotRegisterSameModuleTwice() {
    // first registration
    testStudent.registerModule(testModule1, LocalDate.now(), "REGISTERED"); //
    studentRepo.saveAndFlush(testStudent); //

    // second registration
    entityManager.clear();

    //Student found = studentRepo.findByIdWithRegistrations(testStudent.getId()).get();
    Optional<Student> optionalStudent = studentRepo.findByIdWithRegistrations(testStudent.getId());
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();

    found.registerModule(testModule1, LocalDate.now(), "DUPLICATE"); //

    assertThrows(DataIntegrityViolationException.class, () -> {
      studentRepo.saveAndFlush(found);
    });
  }

  @Test
  void testModuleCanRetrieveItsRegistrationsAndGrades() {
    testStudent.registerModule(testModule1, LocalDate.now(), "REGISTERED");
    testStudent.addGrade(90, testModule1);
    studentRepo.saveAndFlush(testStudent);
    entityManager.clear();

    Optional<Module> optionalModule = moduleRepo.findById(testModule1.getCode());
    assertThat(optionalModule).isPresent();
    Module found = optionalModule.get();

    assertThat(found.getRegistrations()).hasSize(1);
    assertThat(found.getGrades()).hasSize(1);
    assertThat(found.getRegistrations().iterator().next().getStatus()).isEqualTo("REGISTERED");
    assertThat(found.getGrades().iterator().next().getScore()).isEqualTo(90);
  }

  @Test
  void testFindByIdWithGrades_Success() {
    // Add a grade so the collection isn't empty
    testStudent.addGrade(90, testModule1);
    studentRepo.saveAndFlush(testStudent);
    entityManager.clear();

    // Call the method directly
    Optional<Student> found = studentRepo.findByIdWithGrades(testStudent.getId());

    assertThat(found).isPresent();

    // This assertion proves the "FETCH" part of the query worked,
    // as the 'grades' collection is immediately accessible.
    assertThat(found.get().getGrades()).hasSize(1);
    assertThat(found.get().getGrades().iterator().next().getScore()).isEqualTo(90);
  }

  @Test
  void testFindByIdWithRegistrations_Success() {
    testStudent.registerModule(testModule1, LocalDate.now(), "REGISTERED");
    studentRepo.saveAndFlush(testStudent);
    entityManager.clear();

    Optional<Student> found = studentRepo.findByIdWithRegistrations(testStudent.getId());

    assertThat(found).isPresent();
    // This assertion proves the "FETCH" part of the query worked
    assertThat(found.get().getRegistrations()).hasSize(1);
    assertThat(found.get().getRegistrations().iterator().next().getStatus()).isEqualTo("REGISTERED");
  }

  @Test
  void testFindByUserName_Success() {
    // Since in setup we already have one student
    // we don't need to arrange a new one

    Optional<Student> found = studentRepo.findByUserName("jWang");


    assertThat(found).isPresent(); // assert Optional is not empty
    assertThat(found.get().getFirstName()).isEqualTo("James");
    assertThat(found.get().getId()).isEqualTo(testStudent.getId());
  }

  @Test
  void testFindByUserName_NotFound() {
    // find a non-exist username
    Optional<Student> found = studentRepo.findByUserName("a-user-that-does-not-exist");

    // should return empty
    assertThat(found).isEmpty();
  }

  @Test
  void testGetGradeReturnsNullWhenModuleIsNull() {
    Grade result = testStudent.getGrade(null);
    assertThat(result).isNull();
  }

  @Test
  void testGetGrade_CoversContinueBranch_WhenModuleIsNull() {
    Grade brokenGrade = new Grade();
    brokenGrade.setScore(0);
    testStudent.addGrade(brokenGrade);

    testStudent.getGrades().add(brokenGrade);

    testStudent.addGrade(85, testModule1);

    Module dummyModule = new Module();
    dummyModule.setCode("NON_EXISTENT_CODE");

    Grade result = testStudent.getGrade(dummyModule);

    assertThat(result).isNull();
  }

}
