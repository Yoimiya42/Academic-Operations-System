package uk.ac.ucl.comp0010.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.Set;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.ucl.comp0010.controller.ExcelToGradesController;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.dto.ExcelProcessResultDto;
import uk.ac.ucl.comp0010.exception.InvalidRowException;
import uk.ac.ucl.comp0010.exception.RegistrationNotFoundException;
import uk.ac.ucl.comp0010.exception.ResourceAlreadyExistsException;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.service.ExcelToGradesService;
import uk.ac.ucl.comp0010.service.GradeService;
import uk.ac.ucl.comp0010.service.RegistrationService;
import uk.ac.ucl.comp0010.repository.StudentRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExcelToGradesServiceTest {

  @Mock
  private RegistrationService registrationService;

  @Mock
  private GradeService gradeService;

  @Mock
  private StudentRepository studentRepository;

  @InjectMocks
  private ExcelToGradesService excelToGradesService;

  private Workbook workbook;
  private Sheet sheet;

  @BeforeEach
  void setUpWorkbook() {
    workbook = new XSSFWorkbook();
    sheet = workbook.createSheet("Sheet1");

    // Header row (index 0)
    Row header = sheet.createRow(0);
    header.createCell(0).setCellValue("moduleCode");
    header.createCell(1).setCellValue("studentUserName");
    header.createCell(2).setCellValue("grade");
  }

  // ---------- processRow tests ----------

  @Test
  void processRow_nullCells_throwsInvalidRowException() {
    // all cells null
    Cell student = null;
    Cell module = null;
    Cell grade = null;

    assertThrows(
        InvalidRowException.class,
        () -> excelToGradesService.processRow(student, module, grade, 2)
    );
  }

  @Test
  void processRow_nonNumericGrade_throwsInvalidRowException() {
    Row row = sheet.createRow(1);
    Cell studentCell = row.createCell(1);
    Cell moduleCell = row.createCell(0);
    Cell gradeCell = row.createCell(2);

    studentCell.setCellValue("student1");
    moduleCell.setCellValue("COMP0001");
    gradeCell.setCellValue("notANumber"); // string instead of numeric

    InvalidRowException ex = assertThrows(
        InvalidRowException.class,
        () -> excelToGradesService.processRow(studentCell, moduleCell, gradeCell, 2)
    );
    assertTrue(ex.getMessage().contains("Grade is not numeric"));
  }

  @Test
  void processRow_validRow_createsGrade() {
    int rowIndex = 2;

    // Arrange: build a row with valid data
    Row row = sheet.createRow(1);
    Cell moduleCell = row.createCell(0);
    Cell studentCell = row.createCell(1);
    Cell gradeCell = row.createCell(2);

    String studentUserName = "student1";
    String moduleCode = "COMP0001";
    int gradeValue = 85;

    moduleCell.setCellValue(moduleCode);
    studentCell.setCellValue(studentUserName);
    gradeCell.setCellValue(gradeValue);

    // Registration exists for student+module
    Registration reg = mock(Registration.class);
    Module module = mock(Module.class);
    when(module.getCode()).thenReturn(moduleCode);
    when(reg.getModule()).thenReturn(module);
    when(registrationService.getStudentRegistrations(studentUserName))
        .thenReturn(Set.of(reg));

    // Student exists
    Student student = mock(Student.class);
    when(student.getId()).thenReturn(123L);
    when(studentRepository.findByUserName(studentUserName))
        .thenReturn(java.util.Optional.of(student));

    // Grade service succeeds
    GradeResponseDto gradeResponse = mock(GradeResponseDto.class);
    when(gradeService.createGrade(any(GradeRequestDto.class)))
        .thenReturn(gradeResponse);

    // Act + Assert: no exception
    assertDoesNotThrow(() ->
        excelToGradesService.processRow(studentCell, moduleCell, gradeCell, rowIndex)
    );

    // Verify interactions
    verify(registrationService).getStudentRegistrations(studentUserName);
    verify(studentRepository).findByUserName(studentUserName);
    verify(gradeService).createGrade(any(GradeRequestDto.class));
  }

  @Test
  void processRow_duplicateGrade_throwsInvalidRowException() {
    int rowIndex = 3;

    Row row = sheet.createRow(1);
    Cell moduleCell = row.createCell(0);
    Cell studentCell = row.createCell(1);
    Cell gradeCell = row.createCell(2);

    String studentUserName = "student1";
    String moduleCode = "COMP0001";
    int gradeValue = 90;

    moduleCell.setCellValue(moduleCode);
    studentCell.setCellValue(studentUserName);
    gradeCell.setCellValue(gradeValue);

    // Registration exists
    Registration reg = mock(Registration.class);
    Module module = mock(Module.class);
    when(module.getCode()).thenReturn(moduleCode);
    when(reg.getModule()).thenReturn(module);
    when(registrationService.getStudentRegistrations(studentUserName))
        .thenReturn(Set.of(reg));

    // Student exists
    Student student = mock(Student.class);
    when(student.getId()).thenReturn(456L);
    when(studentRepository.findByUserName(studentUserName))
        .thenReturn(java.util.Optional.of(student));

    // Grade already exists -> service throws DuplicateResourceException
    when(gradeService.createGrade(any(GradeRequestDto.class)))
        .thenThrow(new ResourceAlreadyExistsException(ResultCode.RESOURCE_ALREADY_EXISTS,"grade already exists"));

    InvalidRowException ex = assertThrows(
        InvalidRowException.class,
        () -> excelToGradesService.processRow(studentCell, moduleCell, gradeCell, rowIndex)
    );

    String msg = ex.getMessage();
    assertTrue(msg.contains("Grade already assigned for student " + studentUserName));
    assertTrue(msg.contains("on module " + moduleCode));
    assertTrue(msg.contains("Line " + rowIndex + " ignored."));

    // Verify we *did* attempt to create the grade
    verify(gradeService).createGrade(any(GradeRequestDto.class));
  }


  @Test
  void processRow_registrationNotFound_throwsRegistrationNotFoundException() {
    Row row = sheet.createRow(1);
    Cell studentCell = row.createCell(1);
    Cell moduleCell = row.createCell(0);
    Cell gradeCell = row.createCell(2);

    studentCell.setCellValue("student1");
    moduleCell.setCellValue("COMP0001");
    gradeCell.setCellValue(85.0);

    // no registrations for student1
    when(registrationService.getStudentRegistrations("student1"))
        .thenReturn(Collections.emptySet());

    RegistrationNotFoundException ex = assertThrows(
        RegistrationNotFoundException.class,
        () -> excelToGradesService.processRow(studentCell, moduleCell, gradeCell, 2)
    );
    assertTrue(ex.getMessage().contains("Registration for module COMP0001"));
  }

  // ---------- processExcel tests ----------

  @Test
  void processExcel_collectsRowLevelErrors_andNoSuccessesBecauseOfPlaceholderThrow() throws Exception {
    // Row 1: valid-looking data but will hit placeholder InvalidRowException at end of processRow
    Row row1 = sheet.createRow(1);
    row1.createCell(0).setCellValue("COMP0001");  // moduleCode
    row1.createCell(1).setCellValue("student1");  // studentUserName
    row1.createCell(2).setCellValue(80.0);        // grade

    Registration reg = mock(Registration.class);
    Module module = mock(Module.class);
    when(module.getCode()).thenReturn("COMP0001");
    when(reg.getModule()).thenReturn(module);
    when(registrationService.getStudentRegistrations("student1"))
        .thenReturn(Set.of(reg));

    // Row 2: missing grade cell -> InvalidRowException
    Row row2 = sheet.createRow(2);
    row2.createCell(0).setCellValue("COMP0002");
    row2.createCell(1).setCellValue("student2");
    // grade cell null

    lenient().when(registrationService.getStudentRegistrations("student2"))
        .thenReturn(Set.of(reg));

    // Write workbook to InputStream
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    workbook.write(bos);
    InputStream in = new ByteArrayInputStream(bos.toByteArray());

    ExcelProcessResultDto result = excelToGradesService.processExcel(in);

    // Because processRow currently always throws at the end,
    // successCount will be 0 and there will be errors for both rows.
    assertEquals(0, result.getSuccessCount());
    assertEquals(2, result.getErrors().size());

    // Messages should contain our error texts
    assertTrue(result.getErrors().stream()
        .anyMatch(msg -> msg.contains("Invalid row on line")));
  }

  @Test
  void processExcel_unexpectedRowLevelException_isCapturedAsGenericError() throws Exception {
    // One row that triggers an unexpected exception inside processRow
    Row row = sheet.createRow(1);
    row.createCell(0).setCellValue("COMP0003");
    row.createCell(1).setCellValue("boomStudent");
    row.createCell(2).setCellValue(75.0);

    // Make registrationService itself throw -> generic Exception catch
    when(registrationService.getStudentRegistrations("boomStudent"))
        .thenThrow(new IllegalStateException("DB error"));

    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    workbook.write(bos);
    InputStream in = new ByteArrayInputStream(bos.toByteArray());

    ExcelProcessResultDto result = excelToGradesService.processExcel(in);

    assertEquals(0, result.getSuccessCount());
    assertEquals(1, result.getErrors().size());
    assertTrue(result.getErrors().get(0).contains("Error on line"));
    assertTrue(result.getErrors().get(0).contains("DB error"));
  }

  @Test
  void processExcel_invalidExcelStream_throwsRuntimeException() {
    // Not a real Excel file -> WorkbookFactory.create(...) will fail
    InputStream badStream = new ByteArrayInputStream("not an excel file".getBytes());

    RuntimeException ex = assertThrows(
        RuntimeException.class,
        () -> excelToGradesService.processExcel(badStream)
    );
    assertTrue(ex.getMessage().contains("Failed to parse Excel file"));
  }
}
