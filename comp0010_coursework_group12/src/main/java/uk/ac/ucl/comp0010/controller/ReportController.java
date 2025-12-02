package uk.ac.ucl.comp0010.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.service.ReportService;

/**
 * REST controller for custom reporting functionalities, which are not covered by SDR.
 * This controller provides endpoints for calculating aggregate data, such as average grades.
 *
 * @author Tianyi
 */
@RestController
@RequestMapping("/api/report")
public class ReportController {
  @Autowired
  private ReportService reportService;

  /**
   * Calculates the average grade for a specific student.
   *
   * @param id the ID of the student.
   * @return a {@link ResponseEntity} containing a map
   *     with {@code studentId} and {@code averageGrade}.
   *     Returns HTTP 200 on success, or 404 if the student is not found.
   */
  @GetMapping("/students/{id}/average-grade")
  public ResponseEntity<Object> getStudentAvgGrade(@PathVariable("id") Long id) {
    double average = reportService.computeStudentAvgGrade(id);
    return ResponseEntity.ok(Map.of("studentId", id, "averageGrade", average));

  }

  /**
   * Calculates the average grade for a specific module.
   *
   * @param code the unique module code of the module.
   * @return a {@link ResponseEntity} containing a map
   *     with {@code moduleCode} and {@code averageGrade}.
   *     Returns HTTP 200 on success, or 404 if the module is not found.
   */
  @GetMapping("/modules/{code}/average-grade")
  public ResponseEntity<Object> getModuleAvgGrade(@PathVariable("code") String code) {
    double average = reportService.computeModuleAvgGrade(code);
    return ResponseEntity.ok(Map.of("moduleCode", code, "averageGrade", average));

  }

  /**
   * Triggers the calculation of a student's average grade and sends a notification email.
   *
   * @param studentId the ID of the student.
   * @return a {@link ResponseEntity} with the calculated average grade and a status message.
   *     Returns HTTP 200 on success, or 404 if the student is not found.
   */
  @PostMapping("/students/{id}/email-average-grade")
  public ResponseEntity<Object> emailStudentAvgGrade(@PathVariable("id") Long studentId) {
    double average = reportService.computeAndEmailStudentAvgGrade(studentId);

    return ResponseEntity.ok(Map.of(
        "studentId", studentId,
        "averageGrade", average,
        "message", "Average grade calculated and email notification attempted."
    ));
  }
}
