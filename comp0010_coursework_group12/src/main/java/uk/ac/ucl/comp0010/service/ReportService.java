package uk.ac.ucl.comp0010.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.GradeRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;

/**
 * Service layer responsible for business logic relating to academic reports and calculations.
 * It primarily focuses on aggregating data from existing repositories (Student, Module, Grade).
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
  private EmailService emailService;


  /**
   * Computes the average grade for a specific student across all their recorded grades.
   *
   * @param studentId the ID of the student.
   * @return the calculated average grade, or 0.0 if the student has no recorded grades.
   * @throws ResourceNotFoundException if a student with the given ID does not exist.
   */
  @Transactional(readOnly = true)
  public Double computeStudentAvgGrade(Long studentId) {
    Student student = studentRepository.findById(studentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            ResultCode.STUDENT_NOT_FOUND,
            "Student not found with id:" + studentId
        ));

    List<Grade> grades = gradeRepository.findAllByStudentId(studentId);

    if (grades == null || grades.isEmpty()) {
      return 0.0;
    }

    return grades.stream()
        .filter(grade -> grade.getScore() != null)
        .mapToDouble(Grade::getScore)
        .average()
        .orElse(0.0);
  }

  /**
   * Computes the average grade received by all students who have taken a specific module.
   *
   * @param moduleCode the unique code of the module.
   * @return the calculated average grade for the module, or 0.0 if no grades are recorded.
   * @throws ResourceNotFoundException if a module with the given code does not exist.
   */
  @Transactional(readOnly = true)
  public Double computeModuleAvgGrade(String moduleCode) {
    Module module = moduleRepository.findByCode(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException(
            ResultCode.MODULE_NOT_FOUND,
            "Module not found with code" + moduleCode
        ));

    List<Grade> grades = gradeRepository.findAllByModuleCode(moduleCode);

    if (grades == null || grades.isEmpty()) {
      return 0.0;
    }

    return grades.stream()
        .filter(grade -> grade.getScore() != null)
        .mapToDouble(Grade::getScore)
        .average()
        .orElse(0.0);
  }

  /**
   * Compute average grade and send to student by email.
   *
   * @param studentId the ID of the student.
   * @return the calculated average grade for the student.
   * @throws ResourceNotFoundException if a student with the given id does not found.
   */
  @Transactional
  public Double computeAndEmailStudentAvgGrade(Long studentId) {
    Student student = studentRepository.findById(studentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            ResultCode.STUDENT_NOT_FOUND,
            "Student not found with id: " + studentId
        ));

    Double avgGrade = computeStudentAvgGrade(studentId);

    String recipient = student.getEmail();
    String firstname = student.getFirstName();
    String subject = "Average Grade";
    String body = String.format(
        "Dear %s, \n\n your average grade is: %.2f. \n",
        firstname != null ? firstname : " ",
        avgGrade
    );

    if (recipient != null && !recipient.isEmpty()) {
      emailService.sendSimpleMail(recipient, subject, body);
    } else {
      System.err.println("StudentId " + studentId
          + " has no email address. Email sending skipped.");
    }

    return avgGrade;
  }


}
