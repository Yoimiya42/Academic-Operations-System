package uk.ac.ucl.comp0010.controller;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

  private GradeService gradeService;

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




}
