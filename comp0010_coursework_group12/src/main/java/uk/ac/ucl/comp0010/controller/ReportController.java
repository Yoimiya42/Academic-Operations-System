package uk.ac.ucl.comp0010.controller;

import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.dto.GradeReportDto;
import uk.ac.ucl.comp0010.service.ReportService;

/**
 * REST controller for custom reporting functionalities.
 * Refactored to use DTOs and Facade pattern.
 *
 * @author Tiany
 */
@RestController
public class ReportController {

  @Autowired
  private ReportService reportService;

  /**
   * Calculates the average grade for a specific student.
   *
   * @param id the ID of the student.
   * @return a ResponseEntity containing the GradeReportDTO.
   */
  @GetMapping("/admin/report/students/{id}/average-grade")
  public ResponseEntity<GradeReportDto> getStudentAvgGrade(@PathVariable("id") Long id) {
    GradeReportDto report = reportService.computeStudentAvgGrade(id);
    return ResponseEntity.ok(report);
  }

  /**
   * Calculates the average grade for a specific module.
   *
   * @param code the unique module code.
   * @return a ResponseEntity containing the GradeReportDTO.
   */
  @GetMapping("/admin/report/modules/{code}/average-grade")
  public ResponseEntity<GradeReportDto> getModuleAvgGrade(@PathVariable("code") String code) {
    GradeReportDto report = reportService.computeModuleAvgGrade(code);
    return ResponseEntity.ok(report);
  }

  /**
   * Triggers calculation and email notification.
   *
   * @param studentId the ID of the student.
   * @return a ResponseEntity containing the GradeReportDTO with status message.
   */
  @PostMapping("/admin/report/students/{id}/email-average-grade")
  public ResponseEntity<GradeReportDto> emailStudentAvgGrade(@PathVariable("id") Long studentId) {
    GradeReportDto report = reportService.computeAndEmailStudentAvgGrade(studentId);
    return ResponseEntity.ok(report);
  }

  /**
   * Calculates the average grade for the currently logged-in student.
   * The username is extracted from the security token (Principal).
   *
   * @param principal the security principal containing authentication details of the current user;
   * @return a ResponseEntity containing the GradeReportDTO with status message.
   */
  @GetMapping("/student/me/average-grade")
  public ResponseEntity<GradeReportDto> getMyAverageGrade(Principal principal) {
    if (principal == null) {
      return ResponseEntity.status(401).build();
    }

    String username = principal.getName(); // get username from token

    GradeReportDto report = reportService.computeStudentAvgGradeByUsername(username);

    return ResponseEntity.ok(report);
  }
}