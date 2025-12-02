package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.qos.logback.core.testUtil.MockInitialContext;
import java.awt.dnd.MouseDragGestureRecognizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.apache.tomcat.util.http.parser.TE;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.repository.GradeRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;


@ExtendWith(MockitoExtension.class)
public class ReportServiceTest {
  @Mock
  private StudentRepository studentRepository;
  @Mock
  private GradeRepository gradeRepository;
  @Mock
  private ModuleRepository moduleRepository;

  @Mock
  private EmailService emailService;

  @InjectMocks
  private ReportService reportService;

  private static final Long TEST_STUDENT_ID = 1L;
  private static final String TEST_MODULE_CODE_1 = "COMP0010";
  private static final String TEST_MODULE_CODE_2 = "MATH0014";
  private static final String TEST_EMAIL = "jw@outlook.com";

  private Student testStudent;
  private Module testModule1;
  private Module testModule2;

  @BeforeEach
  void setup() {
    testStudent = new Student(TEST_STUDENT_ID, "James", "Wang", "JamesW", TEST_EMAIL);
    testModule1 = new Module("SWE", TEST_MODULE_CODE_1, true);
    testModule2 = new Module("Algebra", TEST_MODULE_CODE_2, false);

    testStudent.registerModule(testModule1, LocalDate.now(), "A");
    testStudent.addGrade(85, testModule1);
    testStudent.registerModule(testModule2, LocalDate.now(), "B");
    testStudent.addGrade(90, testModule2);

  }

  @Test
  void testComputeStudentAvgGrade_Success() {
    when(studentRepository.findById(TEST_STUDENT_ID)).thenReturn(Optional.of(testStudent));

    when(gradeRepository.findAllByStudentId(TEST_STUDENT_ID)).thenReturn(new ArrayList<>(testStudent.getGrades()));

    Double avgGrade = reportService.computeStudentAvgGrade(TEST_STUDENT_ID);

    assertEquals(87.5, avgGrade);

    verify(gradeRepository).findAllByStudentId(TEST_STUDENT_ID);
  }

  @Test
  void testComputeStudentAvgGrade_IgnoreNullGrades() {
    Student emptyStudent = new Student(2L, "Peter", "Zhang", "PeterZ", "email");

    emptyStudent.registerModule(testModule1, LocalDate.now(), "A");
    emptyStudent.addGrade(80, testModule1);
    emptyStudent.registerModule(testModule2, LocalDate.now(), "B");
    emptyStudent.addGrade(null, testModule2);

    when(studentRepository.findById(2L)).thenReturn(Optional.of(emptyStudent));
    when(gradeRepository.findAllByStudentId(2L))
        .thenReturn(new ArrayList<>(emptyStudent.getGrades()));

    Double average = reportService.computeStudentAvgGrade(2L);

    assertEquals(80.0, average);
  }

  @Test
  void testComputeStudentAvgGrade_NoGrades() {
    Student emptyStudent = new Student(2L, "Peter", "Zhang", "PeterZ", "email");

    when(studentRepository.findById(2L)).thenReturn(Optional.of(emptyStudent));
    when(gradeRepository.findAllByStudentId(2L)).thenReturn(null);

    Double average = reportService.computeStudentAvgGrade(2L);

    assertEquals(0.0, average);
  }

  @Test
  void testComputeStudentAvgGrade_StudentNotFound() {
    when(studentRepository.findById(anyLong())).thenReturn(Optional.empty());

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
      reportService.computeStudentAvgGrade(3L);
    });

    assertEquals(ResultCode.STUDENT_NOT_FOUND, exception.getResultCode());
  }

  @Test
  void testComputeAndEmailAvgGrade_Success() {
    when(studentRepository.findById(TEST_STUDENT_ID)).thenReturn(Optional.of(testStudent));

    when(gradeRepository.findAllByStudentId(TEST_STUDENT_ID)).thenReturn(new ArrayList<>(testStudent.getGrades()));

    Double result = reportService.computeAndEmailStudentAvgGrade(TEST_STUDENT_ID);

    assertEquals(87.5, result);

    verify(emailService, times(1)).sendSimpleMail(
        eq(TEST_EMAIL),
        anyString(),
        anyString()
    );
  }

  @Test
  void testComputeModuleAvgGrade_Success() {
    when(moduleRepository.findByCode(TEST_MODULE_CODE_1)).thenReturn(Optional.of(testModule1));
    when(moduleRepository.findByCode(TEST_MODULE_CODE_2)).thenReturn(Optional.of(testModule2));

    when(gradeRepository.findAllByModuleCode(TEST_MODULE_CODE_1))
        .thenReturn(new ArrayList<>(testModule1.getGrades()));
    when(gradeRepository.findAllByModuleCode(TEST_MODULE_CODE_2))
        .thenReturn(new ArrayList<>(testModule2.getGrades()));

    Double avgGrade1 = reportService.computeModuleAvgGrade(TEST_MODULE_CODE_1);
    Double avgGrade2 = reportService.computeModuleAvgGrade(TEST_MODULE_CODE_2);

    assertEquals(85, avgGrade1);
    assertEquals(90, avgGrade2);

    verify(gradeRepository).findAllByModuleCode(TEST_MODULE_CODE_1);
    verify(gradeRepository).findAllByModuleCode(TEST_MODULE_CODE_2);

  }

  @Test
  void testComputeModuleAvgGrade_IgnoreNullGrades() {
    String moduleCode = "COMP0099";
    Module moduleWithNulls = new Module("Test Module", moduleCode, false);

    Student dummyStudent = new Student(2L, "Tester", "T", "test", "test@email.com");

    dummyStudent.addGrade(80, moduleWithNulls);
    dummyStudent.addGrade(null, moduleWithNulls);

    when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(moduleWithNulls));

    when(gradeRepository.findAllByModuleCode(moduleCode))
        .thenReturn(new ArrayList<>(moduleWithNulls.getGrades()));

    Double average = reportService.computeModuleAvgGrade(moduleCode);

    assertEquals(80.0, average);
  }

  @Test
  void testComputeModuleAvgGrade_NoGrades() {
    when(moduleRepository.findByCode(TEST_MODULE_CODE_1)).thenReturn(Optional.of(testModule1));
    when(gradeRepository.findAllByModuleCode(TEST_MODULE_CODE_1)).thenReturn(Collections.emptyList());

    Double average = reportService.computeModuleAvgGrade(TEST_MODULE_CODE_1);

    assertEquals(0.0, average);
  }

  @Test
  void testComputeModuleAvgGrade_ModuleNotFound() {
    when(moduleRepository.findByCode(anyString())).thenReturn(Optional.empty());

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
      reportService.computeModuleAvgGrade("NON_EXISTENT_CODE");
    });

    assertEquals(ResultCode.MODULE_NOT_FOUND, exception.getResultCode());
  }
}
