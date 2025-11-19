package uk.ac.ucl.comp0010.service.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.GradeRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;
import uk.ac.ucl.comp0010.service.GradeService;

class GradeServiceImplTest {

  @Mock
  private GradeRepository gradeRepository;

  @Mock
  private StudentRepository studentRepository;

  @Mock
  private ModuleRepository moduleRepository;

  @InjectMocks
  private GradeService gradeService;

  private Student student;
  private Module module;
  private Grade grade;

  @BeforeEach
  void setUp() throws NoSuchFieldException, IllegalAccessException {
    MockitoAnnotations.initMocks(this);

    student = new Student(42L, "Fangming", "Luan", "Yoimiya", "yoimiyacyy@gamil.com");

    module = new Module("Software Engineering", "COMP0010", true);

    grade = new Grade(99, module);
    Field idField = Grade.class.getDeclaredField("id");
    idField.setAccessible(true);
    idField.set(grade, 10L);

    student.addGrade(grade);
  }
}