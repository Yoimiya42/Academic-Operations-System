package uk.ac.ucl.comp0010.controller;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.common.Result;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.service.GradeService;

/**
 * REST endpoints for managing grade resources.
 */

@RestController
@RequestMapping("/grades")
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
  @PostMapping
  public ResponseEntity<Result<GradeResponseDto>> createRequestDto(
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
  @GetMapping("/{gradeId}")
  public ResponseEntity<Result<GradeResponseDto>> readRequestDto(
      @PathVariable Long gradeId) {
    GradeResponseDto gradeResponseDto = gradeService.readGrade(gradeId);

    return ResponseEntity
        .status(HttpStatus.OK)
        .body(Result.success(gradeResponseDto));
  }

}
