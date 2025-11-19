package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.model.Module;

/**
 * Test for {@link GradeRepository}
 *
 * @author Fangming Luan
 */

@DataJpaTest
class GradeRepositoryTest {

  @Autowired
  private GradeRepository gradeRepository;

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
        new Student(42L,"Fangming", "Luan", "Yoimiya", "yoimiyacyy@gmail.com"));
    anotherStudent = studentRepository.saveAndFlush(
        new Student(77L, "Xinming", "Xu", "Cecelia", "ceceliaxxm@gmail.com"));
    module = moduleRepository.saveAndFlush(
        new Module("Software Engineering","COMP0010", true));
    anotherModule = moduleRepository.saveAndFlush(
        new Module("Database", "COMP0042", false));
  }

  private Grade persistGrade(Student student, int score, Module module) {
    Grade grade = new Grade(score, module);
    grade.setStudent(student);
    return gradeRepository.save(grade);
  }

  @Test
  void testFindByStudentIdAndModuleCode_returnsMatchingGrade() {
    Grade grade = persistGrade(student, 82, module);

    Optional<Grade> result = gradeRepository.findByStudentIdAndModuleCode(
        student.getId(), module.getCode());

    assertTrue(result.isPresent());
    assertEquals(grade.getId(), result.get().getId());
  }

  @Test
  void testFindAllByStudentId_returnsAllStudentGrades() {
    persistGrade(student, 42, module);
    persistGrade(student, 99, anotherModule);

    List<Grade> grades = gradeRepository.findAllByStudentId(student.getId());

    assertEquals(2, grades.size());
  }

  @Test
  void testFindAllByModuleCode_returnsAllGradesForModule() {
    persistGrade(student,95, module);
    persistGrade(anotherStudent, 100, module);

    List<Grade> grades = gradeRepository.findAllByModuleCode(module.getCode());

    assertEquals(2, grades.size());
  }

  @Test
  void testExistsByStudentIdAndModuleCode_detectsDuplicates() {
    persistGrade(student, 42, module);
    boolean ifExists = gradeRepository.existsByStudentIdAndModuleCode(
        student.getId(), module.getCode());

    assertTrue(ifExists);
  }
}