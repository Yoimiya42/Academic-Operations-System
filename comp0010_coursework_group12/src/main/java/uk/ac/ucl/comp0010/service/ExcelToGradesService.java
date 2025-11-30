package uk.ac.ucl.comp0010.service;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.dto.ExcelProcessResultDto;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.exception.DuplicateResourceException;
import uk.ac.ucl.comp0010.exception.InvalidRowException;
import uk.ac.ucl.comp0010.exception.ModuleNotFoundException;
import uk.ac.ucl.comp0010.exception.RegistrationAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.RegistrationNotFoundException;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.exception.StudentNotFoundException;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.StudentRepository;
import uk.ac.ucl.comp0010.service.GradeService;
import uk.ac.ucl.comp0010.service.RegistrationService;

/**
 * Excel To Grades Service.
 * <ul>
 *   <li>Processes excel to store or change data</li>
 * </ul>
 *
 * @author WaiWai
 */

@Service
public class ExcelToGradesService {

  private final RegistrationService registrationService;
  private final GradeService gradeService;
  private final StudentRepository studentRepository;

  /**
   * Constructor.
   *
   * @param registrationService registration service entity
   * @param gradeService grade service entity
   * @param studentRepository student repository entity
   */
  public ExcelToGradesService(RegistrationService registrationService,
                              GradeService gradeService, StudentRepository studentRepository) {
    this.registrationService = registrationService;
    this.gradeService = gradeService;
    this.studentRepository = studentRepository;
  }

  /**
   * Processes a single Excel row for a student's grade.
   *
   * @param studentUserNameCell cell containing the student's username
   * @param moduleCodeCell cell containing the module code
   * @param gradeCell cell containing the numeric grade
   * @param rowIndex 1-based row index in the Excel sheet (used for error messages)
   * @throws InvalidRowException if the row is invalid or grade is not numeric
   * @throws RegistrationNotFoundException if the registration for the student/module is not found
   */
  public void processRow(Cell studentUserNameCell,
                         Cell moduleCodeCell,
                         Cell gradeCell,
                         int rowIndex) {

    if (studentUserNameCell == null || moduleCodeCell == null || gradeCell == null) {
      throw new InvalidRowException(
          "Invalid row on line "
              + rowIndex
              + " ignored.");
    }

    DataFormatter formatter = new DataFormatter();

    // This will work whether the cell is STRING or NUMERIC
    String studentUserName = formatter.formatCellValue(studentUserNameCell);
    String moduleCode = formatter.formatCellValue(moduleCodeCell);

    int gradeValue;
    try {
      gradeValue = (int) gradeCell.getNumericCellValue();
    } catch (IllegalStateException ex) {
      throw new InvalidRowException(
          "Grade is not numeric on line "
              + rowIndex
              + " ignored.");
    }

    boolean isRegistrationFound = false;

    for (Registration reg : registrationService.getStudentRegistrations(studentUserName)) {
      if (reg.getModule().getCode().equals(moduleCode)) {
        isRegistrationFound = true;
        break;
      }
    }

    if (!isRegistrationFound) {
      throw new RegistrationNotFoundException(
          "Registration for module "
              + moduleCode
              + " not found for student "
              + studentUserName
              + ". Line "
              + rowIndex
              + " ignored.");
    }

    // TODO: once gradeService is implemented:
    // gradeService.addGrade(studentUserName, moduleCode, gradeValue);
    try {
      Student student = studentRepository.findByUserName(studentUserName)
          .orElseThrow(() -> new ResourceNotFoundException("Student "
              + studentUserName
              + " not found"));
      Long studentId = student.getStudentId(); //must change key
      GradeResponseDto gradeResponseDto = gradeService.createGrade(
          new GradeRequestDto(studentId, moduleCode, gradeValue));
    } catch (DuplicateResourceException e) {
      throw new InvalidRowException("Grade already assigned for student "
              + studentUserName
              + " on module "
              + moduleCode
              + ". Line "
              + rowIndex
              + " ignored.");
    }

    //throw new InvalidRowException("Good but the grade part isn't implemented yet.");
  }

  /**
   * Processes an Excel file from the given input stream and returns a summary of the results.
   *
   * @param inputStream input stream of the Excel file
   * @return object containing the number of successful rows and a list of error messages
   */
  public ExcelProcessResultDto processExcel(InputStream inputStream) {
    List<String> errorMessages = new ArrayList<>();
    int successCount = 0;

    try (Workbook workbook = WorkbookFactory.create(inputStream)) {
      Sheet sheet = workbook.getSheetAt(0);
      Iterator<Row> rowIterator = sheet.iterator();
      int iteratorIndex = 0;

      if (rowIterator.hasNext()) {
        rowIterator.next(); // skip header
      }

      while (rowIterator.hasNext()) {
        iteratorIndex++;
        Row row = rowIterator.next();

        try {
          Cell studentUserNameCell = row.getCell(1);
          Cell moduleCodeCell = row.getCell(0);
          Cell gradeCell = row.getCell(2);

          processRow(studentUserNameCell, moduleCodeCell, gradeCell, iteratorIndex);
          successCount++;

        } catch (InvalidRowException | RegistrationNotFoundException e) {
          errorMessages.add(e.getMessage());
        } catch (Exception e) {
          // unexpected row-level issue – don't kill the whole file
          errorMessages.add("Error on line "
              + iteratorIndex
              + ": "
              + e.getMessage());
          // optionally log stacktrace on server:
          // e.printStackTrace();
        }
      }

    } catch (Exception e) {
      throw new RuntimeException("Failed to parse Excel file", e);
    }

    return new ExcelProcessResultDto(successCount, errorMessages);
  }
}