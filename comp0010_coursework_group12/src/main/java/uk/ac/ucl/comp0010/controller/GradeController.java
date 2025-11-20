package uk.ac.ucl.comp0010.controller;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
}
