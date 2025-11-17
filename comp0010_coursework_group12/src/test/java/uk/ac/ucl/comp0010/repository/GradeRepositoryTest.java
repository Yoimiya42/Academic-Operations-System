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
  private Module module;

  @BeforeEach
  void setUp() {
    student = studentRepository.saveAndFlush(
        new Student(42L,"Fangming", "Luan", "Yoimiya", "yoimiyacyy@gmail.com"));
    module = moduleRepository.saveAndFlush(
        new Module("Software Engineering","COMP0010", true));
  }

  private Grade persistGrade(int score, Module module) {
    Grade grade = new Grade(score, module);
    grade.setStudent(student);
    return gradeRepository.save(grade);
  }

  @Test
  void testFindByStudentIdAndModuleCode_returnsMatchingGrade() {
    Grade grade = persistGrade(82, module);

    Optional<Grade> result = gradeRepository.findByStudentIdAndModuleCode(
        student.getId(), module.getCode());

    assertTrue(result.isPresent());
    assertEquals(grade.getId(), result.get().getId());
  }

  @Test
  void testFindAllByStudentId_returnsAllStudentGrades() {
    persistGrade(42, module);
    Module anotherModule = moduleRepository.saveAndFlush(
        new Module("Database", "COMP0042", false));
    persistGrade(99, anotherModule);

    List<Grade> grades = gradeRepository.findAllByStudentId(student.getId());

    assertEquals(2, grades.size());
  }
}