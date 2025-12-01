package uk.ac.ucl.comp0010.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestSecureController {

  @GetMapping("/admin/test")
  public ResponseEntity<String> adminOnly() {
    return ResponseEntity.ok("admin ok");
  }

  @GetMapping("/teachers/test")
  public ResponseEntity<String> teacherOnly() {
    return ResponseEntity.ok("teacher ok");
  }

  @GetMapping("/students/test")
  public ResponseEntity<String> student() {
    return ResponseEntity.ok("student ok");
  }
}
