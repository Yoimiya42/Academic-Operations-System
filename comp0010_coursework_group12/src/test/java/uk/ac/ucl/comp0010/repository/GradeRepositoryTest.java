package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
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
  private GradeRepository repository;

  @Autowired
  private StudentRepository studentRepository;

  @Autowired
  private ModuleRepository moduleRepository;

  private Student student;
  private Module module;

  @BeforeEach
  void setUp() {
    student = studentRepository.saveAndFlush(
        new Student("Fangming", "Luan", "Yoimiya", "yoimiyacyy@gmail.com"));
    module = moduleRepository.saveAndFlush(
        new Module("Software Engineering","COMP0010", true));
  }

}