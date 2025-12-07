package uk.ac.ucl.comp0010.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.common.Result;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.dto.ModuleResponseDto;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.service.GradeService;

/**
 * Controller class for managing teacher-specific operations, primarily related to modules
 * and student grades within those modules.
 * <p>
 * This class handles REST requests under the base path "/teachers/me". It uses
 * Spring Security's {@link Principal} to determine the currently authenticated teacher.
 * </p>
 *
 * @author Fangming Luan
 */

@Slf4j
@RestController
@RequestMapping("/teachers/me")
public class TeacherController {

  private final ModuleRepository moduleRepository;
  private final GradeService gradeService;


  /**
   * Constructs a new TeacherController with the required dependencies.
   *
   * @param moduleRepository The repository for accessing module data.
   * @param gradeService The service for managing student grades.
   */
  public TeacherController(ModuleRepository moduleRepository,
      GradeService gradeService) {
    this.moduleRepository = moduleRepository;
    this.gradeService = gradeService;
  }

  /**
   * Retrieves a list of all modules taught by the currently authenticated teacher.
   *
   * @param principal The security principal representing the authenticated teacher.
   * @return A ResponseEntity containing a Result with a list of ModuleResponseDto objects.
   */
  @GetMapping("/modules")
  public ResponseEntity<Result<List<ModuleResponseDto>>> getMyModules(Principal principal) {

    String teacherUsername = principal.getName();

    List<Module> modules = moduleRepository.findByTeacherUsername(teacherUsername);

    List<ModuleResponseDto> result = modules.stream()
        .map(m -> new ModuleResponseDto(m.getCode(), m.getName()))
        .toList();

    return ResponseEntity.ok(Result.success(result));
  }

  /**
   * Retrieves the grades for all students enrolled in a specific module, provided the
   * authenticated teacher is assigned to that module.
   *
   * @param moduleCode The unique code of the module.
   * @param principal The security principal representing the authenticated teacher.
   * @return A ResponseEntity containing a Result with a list of GradeResponseDto objects.
   * @throws ResourceNotFoundException if the module with the given code is not found.
   */
  @GetMapping("/modules/{moduleCode}/grades")
  public ResponseEntity<Result<List<GradeResponseDto>>> getModuleGrades(
      @PathVariable String moduleCode, Principal principal) {

    Module module = queryModule(moduleCode);

    if (!principal.getName().equals(module.getTeacherUsername())) {
      return ResponseEntity
          .status(HttpStatus.FORBIDDEN)
          .body(Result.failure(ResultCode.FORBIDDEN, "Access denied to module grades"));
    }

    List<GradeResponseDto> grades =
        gradeService.listGradesByModule(moduleCode);

    return ResponseEntity
        .status(HttpStatus.OK)
        .body(Result.success(grades));
  }

  /**
   * Updates a specific student's grade for a module, provided the authenticated teacher
   * is assigned to that module.
   *
   * @param moduleCode The unique code of the module.
   * @param gradeId The ID of the grade entry to update.
   * @param req The request body containing the new grade information.
   * @param principal The security principal representing the authenticated teacher.
   * @return A ResponseEntity containing a Result with the updated GradeResponseDto.
   * @throws ResourceNotFoundException if the module or the grade ID is not found.
   */
  @PutMapping("/modules/{moduleCode}/grades/{gradeId}")
  public ResponseEntity<Result<GradeResponseDto>> updateGrade(
      @Valid @PathVariable String moduleCode,
      @Valid @PathVariable Long gradeId,
      @Valid @RequestBody GradeRequestDto req,
      Principal principal) {

    Module module = queryModule(moduleCode);

    if (!principal.getName().equals(module.getTeacherUsername())) {
      return ResponseEntity
          .status(HttpStatus.FORBIDDEN)
          .body(Result.failure(ResultCode.FORBIDDEN, "Access denied to update grade"));
    }

    GradeResponseDto updated = gradeService.updateGrade(gradeId, req);
    return ResponseEntity.ok(Result.success(updated));
  }

  private Module queryModule(String moduleCode) {
    return moduleRepository.findById(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.MODULE_NOT_FOUND,
            "Module " + moduleCode + " not found"));
  }
}
