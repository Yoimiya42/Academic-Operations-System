package uk.ac.ucl.comp0010.controller;


import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.common.Result;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.service.GradeService;

/**
 * REST endpoints for managing grade resources.
 *
 * @author Fangming Luan, Tianyi
 */

@RestController
@Validated
public class GradeController {

  private final GradeService gradeService;

  public GradeController(GradeService gradeService) {
    this.gradeService = gradeService;
  }

  /**
   * Create a new grade.
   *
   * @param gradeRequestDto grade creation request
   * @return                201 with created grade wrapped in Result
   */
  @PostMapping("/admin/grades")
  public ResponseEntity<Result<GradeResponseDto>> createGrade(
      @Valid @RequestBody GradeRequestDto gradeRequestDto) {
    GradeResponseDto gradeResponseDto = gradeService.createGrade(gradeRequestDto);
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(Result.success(gradeResponseDto));
  }

  /**
   * Read a grade by ID.
   *
   * @param gradeId grade identifier
   * @return        200 with grade data wrapped in Result
   */
  @GetMapping("/admin/grades/{gradeId}")
  public ResponseEntity<Result<GradeResponseDto>> readGrade(
      @PathVariable Long gradeId) {
    GradeResponseDto gradeResponseDto = gradeService.readGrade(gradeId);

    return ResponseEntity
        .status(HttpStatus.OK)
        .body(Result.success(gradeResponseDto));
  }

  /**
   * Update an existing grade.
   *
   * @param gradeId           ID of the grade to update
   * @param gradeRequestDto   grade update request
   * @return                  200 with updated grade wrapped in Result
   */
  @PutMapping("/admin/grades/{gradeId}")
  public ResponseEntity<Result<GradeResponseDto>> updateGrade(
      @PathVariable Long gradeId,
      @Valid @RequestBody GradeRequestDto gradeRequestDto) {

    GradeResponseDto gradeResponseDto = gradeService.updateGrade(gradeId, gradeRequestDto);
    return ResponseEntity
        .status(HttpStatus.OK)
        .body(Result.success(gradeResponseDto));
  }

  /**
   * Delete a grade by ID.
   *
   * @param gradeId grade identifier
   * @return        204 with empty data payload
   */
  @DeleteMapping("/admin/grades/{gradeId}")
  public ResponseEntity<Result<GradeResponseDto>> deleteGrade(
      @PathVariable Long gradeId) {
    gradeService.deleteGrade(gradeId);
    return ResponseEntity
        .status(HttpStatus.NO_CONTENT)
        .body(Result.success(null));
  }

  /**
   * List grades with optional filter.
   *
   * @param studentId optional studentId filter
   * @param moduleCode optional moduleCode filter
   * @return          list of grades wrapped in Result
   */
  @GetMapping("/admin/grades")
  public ResponseEntity<Result<List<GradeResponseDto>>> listGrades(
      @RequestParam(required = false) Long studentId,
      @RequestParam(required = false) String moduleCode) {

    List<GradeResponseDto> list;
    if (studentId != null) {
      list = gradeService.listGradesByStudent(studentId);
    } else if (moduleCode != null) {
      list = gradeService.listGradesByModule(moduleCode);
    } else {
      list = gradeService.listAllGrades();
    }

    return ResponseEntity
        .status(HttpStatus.OK)
        .body(Result.success(list));
  }

  /**
   * Retrieves the list of grades for the currently authenticated user.
   * This endpoint uses the {@link Principal} object to extract the current user's username
   *     and fetches the corresponding grades from the service.
   *
   * @param principal the authenticated user principal, injected by Spring Security.
   * @return a {@link ResponseEntity} containing a list of {@link GradeResponseDto} objects
   *     and an HTTP 200 OK status.
   */
  @GetMapping("/student/my/grades")
  public ResponseEntity<List<GradeResponseDto>> getMyGrades(Principal principal) {
    List<GradeResponseDto> grades = gradeService.listGradesByUsername(principal.getName());
    return ResponseEntity.ok(grades);
  }
}
