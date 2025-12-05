package uk.ac.ucl.comp0010.controller;

import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.common.Result;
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

}
