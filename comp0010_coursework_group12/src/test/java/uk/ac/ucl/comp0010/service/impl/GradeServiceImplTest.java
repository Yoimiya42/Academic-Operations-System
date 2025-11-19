package uk.ac.ucl.comp0010.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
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
  private GradeServiceImpl gradeService;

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

  @Test
  void testCreateGrade_success() {
    GradeRequestDto request = new GradeRequestDto();
    request.setScore(84);
    request.setStudentId(1L);
    request.setModuleCode("COMP0010");

    when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
    when(moduleRepository.findById("COMP0010")).thenReturn(Optional.of(module));
    when(gradeRepository.findByStudentIdAndModuleCode(1L, "COMP0010"))
        .thenReturn(Optional.empty());
    when(gradeRepository.save(any(Grade.class))).thenReturn(grade);

    GradeResponseDto response = gradeService.createGrade(request);

    assertEquals(10L, response.getGradeId());
    assertEquals(84, response.getScore());
    assertEquals(1L, response.getStudentId());
    assertEquals("Fangming Luan", response.getStudentName());
    assertEquals("COMP0010", response.getModuleCode());
    assertEquals("Software Engineering", response.getModuleName());
  }
}