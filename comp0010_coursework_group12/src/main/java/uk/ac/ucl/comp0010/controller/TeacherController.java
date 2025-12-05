package uk.ac.ucl.comp0010.controller;

import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.common.Result;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.service.GradeService;

@RestController
@RequestMapping("/teachers/me")
public class TeacherController {

  private final ModuleRepository moduleRepository;
  private final GradeService gradeService;

  public TeacherController(ModuleRepository moduleRepository,
      GradeService gradeService) {
    this.moduleRepository = moduleRepository;
    this.gradeService = gradeService;
  }

  @GetMapping("/modules")
  public ResponseEntity<Result<List<Module>>> getMyModules(Principal principal) {
    String teacherUsername = principal.getName();
    List<Module> modules = moduleRepository.findByTeacherUsername(teacherUsername);
    return ResponseEntity.ok(Result.success(modules));
  }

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

  private Module queryModule(String moduleCode) {
    return moduleRepository.findById(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.MODULE_NOT_FOUND,
            "Module " + moduleCode + " not found"));
  }
}
