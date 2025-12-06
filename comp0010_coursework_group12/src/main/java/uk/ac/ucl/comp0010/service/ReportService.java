package uk.ac.ucl.comp0010.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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


/**
 * Service layer responsible for business logic relating to grade calculations and notifications.
 * It focuses on aggregating data from existing repositories (Student, Module, Grade).
 *
 * @author Tianyi
 */
@Service
public class ReportService {

  @Autowired
  private StudentRepository studentRepository;
  @Autowired
  private ModuleRepository moduleRepository;
  @Autowired
  private GradeRepository gradeRepository;

  @Autowired
  private GradeCalculator gradeCalculator;
  @Autowired
  private EmailService emailService;


  /**
   * Computes the average grade for a specific student across all their recorded grades.
   *
   * @param studentId the ID of the student.
   * @return the calculated average grade, or 0.0 if the student has no recorded grades.
   * @throws ResourceNotFoundException if a student with the given ID does not exist.
   */
  @Transactional(readOnly = true)
  public GradeReportDto computeStudentAvgGrade(Long studentId) {
    Student student = studentRepository.findById(studentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            ResultCode.STUDENT_NOT_FOUND,
            "Student not found with id:" + studentId
        ));

    List<Grade> grades = gradeRepository.findAllByStudentId(studentId);

    Double average = gradeCalculator.calculateAverage(grades);

    return new GradeReportDto(studentId, null, "STUDENT", average, "Calculation successful");
  }

  /**
   * Computes the average grade received by all students who have taken a specific module.
   *
   * @param moduleCode the unique code of the module.
   * @return the calculated average grade for the module, or 0.0 if no grades are recorded.
   * @throws ResourceNotFoundException if a module with the given code does not exist.
   */
  @Transactional(readOnly = true)
  public GradeReportDto computeModuleAvgGrade(String moduleCode) {
    Module module = moduleRepository.findByCode(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException(
            ResultCode.MODULE_NOT_FOUND,
            "Module not found with code" + moduleCode
        ));

    List<Grade> grades = gradeRepository.findAllByModuleCode(moduleCode);

    Double average = gradeCalculator.calculateAverage(grades);

    return new GradeReportDto(null, moduleCode, "MODULE", average, "Module average calculated");
  }

  /**
   * Compute average grade and send to student by email.
   *
   * @param studentId the ID of the student.
   * @return the calculated average grade for the student.
   * @throws ResourceNotFoundException if a student with the given id does not found.
   */
  @Transactional
  public GradeReportDto computeAndEmailStudentAvgGrade(Long studentId) {
    GradeReportDto report = computeStudentAvgGrade(studentId);

    Student student = studentRepository.findById(studentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            ResultCode.STUDENT_NOT_FOUND,
            "Student not found with id:" + studentId
        ));

    sendGradeNotification(student, report.averageGrade());

    return new GradeReportDto(
        studentId,
        null,
        "STUDENT",
        report.averageGrade(),
        "Average calculated and email sent"
    );
  }

  private void sendGradeNotification(Student student, Double grade) {
    String recipient = student.getEmail();
    if (recipient != null && !recipient.isEmpty()) {
      String body = String.format("Dear %s, your average is %.2f", student.getFirstName(), grade);
      emailService.sendSimpleMail(recipient, "Average Grade", body);
    }
  }

  /**
   * Facade method: Computes average grade for a student identified by username.
   * Useful for "My Average Grade" feature where we only have the token (username).
   *
   * @param username the username of Student
   * @return the calculated average grade for the student, or 0.0 if no grades are recorded.
   */
  @Transactional(readOnly = true)
  public GradeReportDto computeStudentAvgGradeByUsername(String username) {
    Student student = studentRepository.findByUserName(username)
        .orElseThrow(() -> new ResourceNotFoundException(
            ResultCode.STUDENT_NOT_FOUND,
            "Student not found with username: " + username
        ));

    return computeStudentAvgGrade(student.getId());
  }


}
