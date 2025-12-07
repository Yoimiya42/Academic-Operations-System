package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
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

  @Mock private StudentRepository studentRepository;
  @Mock private ModuleRepository moduleRepository;
  @Mock private GradeRepository gradeRepository;
  @Mock private EmailService emailService;

  @Mock private GradeCalculator gradeCalculator;

  @Spy
  @InjectMocks
  private ReportService reportService;

  // We only test facade pattern, the calculation logic has been tested in GradeCalculatorTest.
  @Test
  void computeStudentAvgGrade_ShouldCoordinateCorrectly() {
    Long studentId = 1L;
    Student mockStudent = new Student();
    List<Grade> mockGrades = List.of(new Grade());

    when(studentRepository.findById(studentId)).thenReturn(Optional.of(mockStudent));

    when(gradeRepository.findAllByStudentId(studentId)).thenReturn(mockGrades);
    when(gradeCalculator.calculateAverage(mockGrades)).thenReturn(88.0);

    GradeReportDto result = reportService.computeStudentAvgGrade(studentId);

    assertEquals(88.0, result.averageGrade());

    verify(studentRepository).findById(studentId);
    verify(gradeCalculator).calculateAverage(mockGrades);
  }

  @Test
  void computeModuleAvgGrade_ShouldCoordinateCorrectly() {
    String moduleCode = "COMP0010";
    Module mockModule = new Module();
    List<Grade> mockGrades = List.of(new Grade());

    when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(mockModule));

    when(gradeRepository.findAllByModuleCode(moduleCode)).thenReturn(mockGrades);
    when(gradeCalculator.calculateAverage(mockGrades)).thenReturn(75.5);

    GradeReportDto result = reportService.computeModuleAvgGrade(moduleCode);

    assertEquals(75.5, result.averageGrade());
    assertEquals("MODULE", result.type());
    verify(moduleRepository).findByCode(moduleCode);
  }

  @Test
  void computeAndEmail_ShouldCallCalculatorAndEmail() {
    Long studentId = 1L;
    Student testStudent = new Student();
    testStudent.setFirstName("John");
    testStudent.setEmail("test@ucl.ac.uk");

    when(studentRepository.findById(studentId)).thenReturn(Optional.of(testStudent));

    when(gradeRepository.findAllByStudentId(studentId)).thenReturn(List.of());

    when(gradeCalculator.calculateAverage(anyList())).thenReturn(90.0);


    reportService.computeAndEmailStudentAvgGrade(studentId);

    verify(emailService).sendSimpleMail(
        eq("test@ucl.ac.uk"),
        anyString(),
        contains("90.00")
    );
  }

  @Test
  void computeModuleAvgGrade_ShouldThrowException_WhenModuleNotFound() {
    String moduleCode = "NON_EXISTENT_CODE";

    when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.empty());

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
      reportService.computeModuleAvgGrade(moduleCode);
    });

    assertEquals(ResultCode.MODULE_NOT_FOUND, exception.getResultCode());
    assertEquals("Module not found with code" + moduleCode, exception.getMessage());

    verify(gradeRepository, never()).findAllByModuleCode(anyString());
    verify(gradeCalculator, never()).calculateAverage(anyList());
  }

  @Test
  void computeStudentAvgGrade_ShouldThrowException_WhenStudentNotFound() {
    Long studentId = 999L;
    when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
      reportService.computeStudentAvgGrade(studentId);
    });

    assertEquals(ResultCode.STUDENT_NOT_FOUND, exception.getResultCode());
    assertEquals("Student not found with id:" + studentId, exception.getMessage());

    verify(gradeRepository, never()).findAllByStudentId(anyLong());
    verify(gradeCalculator, never()).calculateAverage(anyList());
  }

  @Test
  void computeAndEmail_ShouldThrowException_WhenStudentDisappearsBetweenCalls() {
    Long studentId = 1L;
    Student mockStudent = new Student();
    List<Grade> mockGrades = List.of(new Grade());

    // first time return mockStudent, but when sending email return empty
    when(studentRepository.findById(studentId))
        .thenReturn(Optional.of(mockStudent))
        .thenReturn(Optional.empty());

    when(gradeRepository.findAllByStudentId(studentId)).thenReturn(mockGrades);
    when(gradeCalculator.calculateAverage(mockGrades)).thenReturn(80.0);

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
      reportService.computeAndEmailStudentAvgGrade(studentId);
    });

    assertEquals(ResultCode.STUDENT_NOT_FOUND, exception.getResultCode());
    assertEquals("Student not found with id:" + studentId, exception.getMessage());
  }

  @Test
  void computeAndEmail_ShouldNotSendEmail_WhenEmailIsNull() {
    Long studentId = 1L;
    Student student = new Student();
    student.setEmail(null);

    List<Grade> mockGrades = List.of(new Grade());

    when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
    when(gradeRepository.findAllByStudentId(studentId)).thenReturn(mockGrades);
    when(gradeCalculator.calculateAverage(mockGrades)).thenReturn(85.0);

    GradeReportDto result = reportService.computeAndEmailStudentAvgGrade(studentId);

    assertEquals(85.0, result.averageGrade());
    assertEquals("Average calculated and email sent", result.message());

    verify(emailService, never()).sendSimpleMail(anyString(), anyString(), anyString());
  }

  @Test
  void computeAndEmail_ShouldNotSendEmail_WhenEmailIsEmpty() {
    Long studentId = 1L;
    Student student = new Student();
    student.setEmail("");

    List<Grade> mockGrades = List.of(new Grade());

    when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
    when(gradeRepository.findAllByStudentId(studentId)).thenReturn(mockGrades);
    when(gradeCalculator.calculateAverage(mockGrades)).thenReturn(85.0);

    reportService.computeAndEmailStudentAvgGrade(studentId);

    verify(emailService, never()).sendSimpleMail(anyString(), anyString(), anyString());
  }

  @Test
  void computeStudentAvgGradeByUsername_ShouldDelegateToComputeById() {
    String username = "testUser";
    Long studentId = 100L;

    Student mockStudent = new Student(studentId, null, null, username, null);

    when(studentRepository.findByUserName(username)).thenReturn(Optional.of(mockStudent));

    GradeReportDto expectedReport = new GradeReportDto(
        studentId,
        null,
        "STUDENT",      // type
        85.0,           // averageGrade
        "OK"
    );

    doReturn(expectedReport).when(reportService).computeStudentAvgGrade(studentId);

    GradeReportDto result = reportService.computeStudentAvgGradeByUsername(username);

    assertNotNull(result);
    assertEquals(expectedReport, result);
    assertEquals(85.0, result.averageGrade());
    assertEquals("STUDENT", result.type());

    verify(studentRepository).findByUserName(username);
    verify(reportService).computeStudentAvgGrade(studentId);
  }

  @Test
  void computeStudentAvgGradeByUsername_ShouldThrowException_WhenStudentNotFound() {
    String username = "unknownUser";
    when(studentRepository.findByUserName(username)).thenReturn(Optional.empty());

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
      reportService.computeStudentAvgGradeByUsername(username);
    });

    assertEquals(ResultCode.STUDENT_NOT_FOUND, exception.getResultCode());
    assertTrue(exception.getMessage().contains(username));

    verify(reportService, never()).computeStudentAvgGrade(anyLong());
  }
}