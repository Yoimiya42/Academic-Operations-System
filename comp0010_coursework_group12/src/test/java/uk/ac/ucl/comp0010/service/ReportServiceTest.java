package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;

import ch.qos.logback.core.testUtil.MockInitialContext;
import java.awt.dnd.MouseDragGestureRecognizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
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
import uk.ac.ucl.comp0010.component.GradeCalculator;
import uk.ac.ucl.comp0010.dto.GradeReportDto;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.GradeRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

  @Mock StudentRepository studentRepository;
  @Mock ModuleRepository moduleRepository;
  @Mock GradeRepository gradeRepository;
  @Mock EmailService emailService;

  @InjectMocks ReportService reportService;

    when(studentRepository.findById(studentId)).thenReturn(Optional.of(mockStudent));

  private static final Long TEST_STUDENT_ID = 1L;
  private static final String TEST_MODULE_CODE_1 = "SWE101";
  private static final String TEST_MODULE_CODE_2 = "ALG101";
  private static final String TEST_EMAIL = "james@mail.com";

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

// =================== STUDENT AVERAGE TESTS ===================

  @Test
  void testComputeStudentAvgGrade_AllNonNull() {
    when(studentRepository.findById(TEST_STUDENT_ID)).thenReturn(Optional.of(testStudent));
    when(gradeRepository.findAllByStudentId(TEST_STUDENT_ID))
        .thenReturn(new ArrayList<>(testStudent.getGrades()));

    Double avg = reportService.computeStudentAvgGrade(TEST_STUDENT_ID);
    assertEquals(87.5, avg);
  }

  @Test
  void testComputeStudentAvgGrade_WithNullGrade() {
    Student s = new Student(2L, "Peter", "Zhang", "PeterZ", "email@mail.com");
    Module m1 = new Module("M1", "CODE1", true);
    Module m2 = new Module("M2", "CODE2", true);

    s.addGrade(80, m1);
    s.addGrade(null, m2);

    when(studentRepository.findById(2L)).thenReturn(Optional.of(s));
    when(gradeRepository.findAllByStudentId(2L)).thenReturn(new ArrayList<>(s.getGrades()));

    Double avg = reportService.computeStudentAvgGrade(2L);
    assertEquals(80.0, avg);
  }

  @Test
  void testComputeStudentAvgGrade_AllNullGrades() {
    Student s = new Student(3L, "A", "B", "C", "x@mail.com");
    Module m = new Module("Test", "T001", true);
    s.addGrade(null, m);

    when(studentRepository.findById(3L)).thenReturn(Optional.of(s));
    when(gradeRepository.findAllByStudentId(3L)).thenReturn(new ArrayList<>(s.getGrades()));

    Double avg = reportService.computeStudentAvgGrade(3L);
    assertEquals(0.0, avg);
  }

  @Test
  void testComputeStudentAvgGrade_EmptyGradesList() {
    Student s = new Student(4L, "A", "B", "C", "x@mail.com");

    when(studentRepository.findById(4L)).thenReturn(Optional.of(s));
    when(gradeRepository.findAllByStudentId(4L)).thenReturn(Collections.emptyList());

    Double avg = reportService.computeStudentAvgGrade(4L);
    assertEquals(0.0, avg);
  }

  @Test
  void testComputeStudentAvgGrade_StudentNotFound() {
    when(studentRepository.findById(999L)).thenReturn(Optional.empty());

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
        () -> reportService.computeStudentAvgGrade(999L));
    assertEquals(ResultCode.STUDENT_NOT_FOUND, ex.getResultCode());
  }


// =================== MODULE AVERAGE TESTS ===================

  @Test
  void testComputeModuleAvgGrade_AllNonNull() {
    when(moduleRepository.findByCode(TEST_MODULE_CODE_1)).thenReturn(Optional.of(testModule1));
    when(gradeRepository.findAllByModuleCode(TEST_MODULE_CODE_1))
        .thenReturn(new ArrayList<>(testModule1.getGrades()));

    Double avg = reportService.computeModuleAvgGrade(TEST_MODULE_CODE_1);
    assertEquals(85.0, avg);
  }

  @Test
  void testComputeModuleAvgGrade_WithNullGrade() {
    String code = "MNULL";
    Module m = new Module("Test", code, true);

    Grade grade1 = new Grade(null, m);  // null score
    Grade grade2 = new Grade(70, m);    // non-null score

    when(moduleRepository.findByCode(code)).thenReturn(Optional.of(m));
    when(gradeRepository.findAllByModuleCode(code))
        .thenReturn(Arrays.asList(grade1, grade2));

    Double avg = reportService.computeModuleAvgGrade(code);
    assertEquals(70.0, avg);
  }

  @Test
  void testComputeModuleAvgGrade_NullGrades() {
    String code = "NULLGRADES";
    Module m = new Module("TestModule", code, true);

    when(moduleRepository.findByCode(code)).thenReturn(Optional.of(m));
    when(gradeRepository.findAllByModuleCode(code)).thenReturn(null); // null list

    Double avg = reportService.computeModuleAvgGrade(code);
    assertEquals(0.0, avg);
  }



  @Test
  void testComputeModuleAvgGrade_EmptyGrades() {
    when(moduleRepository.findByCode(TEST_MODULE_CODE_2)).thenReturn(Optional.of(testModule2));
    when(gradeRepository.findAllByModuleCode(TEST_MODULE_CODE_2)).thenReturn(Collections.emptyList());

    Double avg = reportService.computeModuleAvgGrade(TEST_MODULE_CODE_2);
    assertEquals(0.0, avg);
  }

  @Test
  void testComputeModuleAvgGrade_ModuleNotFound() {
    when(moduleRepository.findByCode("NON_EXISTENT")).thenReturn(Optional.empty());

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
        () -> reportService.computeModuleAvgGrade("NON_EXISTENT"));
    assertEquals(ResultCode.MODULE_NOT_FOUND, ex.getResultCode());
  }

// =================== EMAIL TESTS ===================

  @Test
  void testComputeAndEmailStudentAvgGrade_Success() {
    when(studentRepository.findById(TEST_STUDENT_ID)).thenReturn(Optional.of(testStudent));
    when(gradeRepository.findAllByStudentId(TEST_STUDENT_ID))
        .thenReturn(new ArrayList<>(testStudent.getGrades()));

    Double avg = reportService.computeAndEmailStudentAvgGrade(TEST_STUDENT_ID);
    assertEquals(87.5, avg);

    verify(emailService, times(1)).sendSimpleMail(eq(TEST_EMAIL), anyString(), anyString());
  }

  @Test
  void testComputeAndEmailStudentAvgGrade_WithEmail() {
    when(studentRepository.findById(TEST_STUDENT_ID)).thenReturn(Optional.of(testStudent));
    when(gradeRepository.findAllByStudentId(TEST_STUDENT_ID))
        .thenReturn(new ArrayList<>(testStudent.getGrades()));

    reportService.computeAndEmailStudentAvgGrade(TEST_STUDENT_ID);

    verify(emailService).sendSimpleMail(eq(TEST_EMAIL), anyString(), anyString());
  }

  @Test
  void testComputeAndEmailStudentAvgGrade_NoEmail() {
    Student s = new Student(2L, "A", "B", "C", null);
    when(studentRepository.findById(2L)).thenReturn(Optional.of(s));
    when(gradeRepository.findAllByStudentId(2L)).thenReturn(Collections.emptyList());

    reportService.computeAndEmailStudentAvgGrade(2L);

    verify(emailService, never()).sendSimpleMail(any(), any(), any());
  }
  @Test
  void testComputeAndEmailStudentAvgGrade_EmptyEmail() {
    Student s = new Student(3L, "A", "B", "C", "");
    when(studentRepository.findById(3L)).thenReturn(Optional.of(s));
    when(gradeRepository.findAllByStudentId(3L)).thenReturn(Collections.emptyList());

    reportService.computeAndEmailStudentAvgGrade(3L);

    verify(emailService, never()).sendSimpleMail(any(), any(), any());
  }


  @Test
  void testComputeStudentAvgGrade_GradesNull() {
    when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
    when(gradeRepository.findAllByStudentId(1L)).thenReturn(null);

    Double avg = reportService.computeStudentAvgGrade(1L);
    assertEquals(0.0, avg);
  }

  @Test
  void testComputeStudentAvgGrade_GradesEmpty() {
    when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
    when(gradeRepository.findAllByStudentId(1L)).thenReturn(Collections.emptyList());

    Double avg = reportService.computeStudentAvgGrade(1L);
    assertEquals(0.0, avg);
  }

  @Test
  void testComputeModuleAvgGrade_GradesEmpty() {
    when(moduleRepository.findByCode("CODE")).thenReturn(Optional.of(testModule1));
    when(gradeRepository.findAllByModuleCode("CODE")).thenReturn(Collections.emptyList());

    Double avg = reportService.computeModuleAvgGrade("CODE");
    assertEquals(0.0, avg);
  }

  @Test
  void testComputeAndEmailStudentAvgGrade_StudentNotFound() {
    when(studentRepository.findById(999L)).thenReturn(Optional.empty());

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
        () -> reportService.computeAndEmailStudentAvgGrade(999L));
    assertEquals(ResultCode.STUDENT_NOT_FOUND, ex.getResultCode());
  }

  @Test
  void testComputeAndEmailStudentAvgGrade_NullFirstName() {
    // Create a student with null first name but a valid email
    Student s = new Student(10L, null, "Doe", "JDoe", "test@mail.com");

    // Mock repository calls
    when(studentRepository.findById(10L)).thenReturn(Optional.of(s));
    when(gradeRepository.findAllByStudentId(10L)).thenReturn(Collections.singletonList(new Grade(80, new Module("Test", "CODE", true))));

    // Call the service
    Double avg = reportService.computeAndEmailStudentAvgGrade(10L);

    // The average grade should be correctly computed
    assertEquals(80.0, avg);

    // Verify that the email was sent using the default " " for first name
    verify(emailService).sendSimpleMail(eq("test@mail.com"), anyString(), contains("Dear  "));
  }

}