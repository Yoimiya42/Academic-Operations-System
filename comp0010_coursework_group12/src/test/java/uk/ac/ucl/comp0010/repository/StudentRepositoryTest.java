package uk.ac.ucl.comp0010.repository;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Student;
import static org.assertj.core.api.Assertions.assertThat;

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
    testModule1 = new Module("SWE", "COMP0010", false);
    testModule2 = new Module("Algebra3", "MATH0014", true);

    // save in h2 repo to get id

  }

  @Test
  void testStudentPropertiesArePersistedCorrectly() {
    testStudent.setFirstName("Harry");
    testStudent.setLastName("Potter");
    testStudent.setUserName("hpotter");
    testStudent.setEmail("new-email@hogwarts.com");


    studentRepo.saveAndFlush(testStudent);
    long studentId = testStudent.getId();
    entityManager.clear();


    Optional<Student> optionalStudent = studentRepo.findById(studentId);
    assertThat(optionalStudent).isPresent();
    Student found = optionalStudent.get();
    //Student found = studentRepo.findById(studentId).get();

    // test all getters
    assertThat(found.getFirstName()).isEqualTo("Harry");
    assertThat(found.getLastName()).isEqualTo("Potter");
    assertThat(found.getUserName()).isEqualTo("hpotter");
    assertThat(found.getEmail()).isEqualTo("new-email@hogwarts.com");
    assertThat(found.getStudentId()).isEqualTo(studentId);
  }

  @Test
  void testModulePropertiesArePersistedCorrectly() {
    testModule1.setName("Logic");
    testModule1.setCode("COMP0009");
    testModule1.setMnc(false);

    moduleRepo.saveAndFlush(testModule1);
    long moduleId = testModule1.getId();
    entityManager.clear();


    Optional<Module> optionalModule = moduleRepo.findById(moduleId);
    assertThat(optionalModule).isPresent();
    Module found = optionalModule.get();

    // test all getters
    assertThat(found.getName()).isEqualTo("Logic");
    assertThat(found.getCode()).isEqualTo("COMP0009");
    assertThat(found.getMnc()).isEqualTo(false);
  }
}
