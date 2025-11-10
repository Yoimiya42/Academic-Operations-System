package uk.ac.ucl.comp0010.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.dto.StudentCreateDto;
import uk.ac.ucl.comp0010.dto.StudentResponseDto;
import uk.ac.ucl.comp0010.service.StudentService;


/**
 * REST Controller for managing Student resources.
 * Handles web requests by delegating all business logic to the {@link StudentService}.
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {
  private final StudentService studentService;

  /**
   * Constructs a new StudentController with the required service.
   * This uses constructor injection to autowire the {@link StudentService}.
   *
   * @param studentService the service responsible for student business logic
   */
  @Autowired
  public StudentController(StudentService studentService) {
    this.studentService = studentService;
  }

  /**
   * Creates a new student in the system.
   * Corresponds to HTTP POST /api/students.
   *
   * @param createDto the {@link uk.ac.ucl.comp0010.dto.StudentCreateDto}
   *     deserialized from the request body, containing the new student's data.
   * @return a {@link ResponseEntity} containing the created {@link StudentResponseDto}
   *     and an HTTP status of 201 (Created).
   */
  @PostMapping
  public ResponseEntity<StudentResponseDto> createStudent(@RequestBody StudentCreateDto createDto) {
    StudentResponseDto savedStudent = studentService.addStudent(createDto);

    return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
  }

  /**
   * Retrieves a single student by their unique ID.
   * Corresponds to HTTP GET /api/students/{id}.
   *
   * @param id the unique identifier of the student, extracted from the URL path.
   * @return a {@link ResponseEntity} containing the {@link StudentResponseDto}
   *     and an HTTP status of 200 (OK).
   * @throws uk.ac.ucl.comp0010.exception.StudentNotFoundException if the ID does not
   *     correspond to an existing student, resulting in an HTTP 404 response.
   */
  @GetMapping("/{id}")
  public ResponseEntity<StudentResponseDto> getStudentById(@PathVariable Long id) {
    StudentResponseDto studentResponseDto = studentService.getStudentById(id);

    return ResponseEntity.ok(studentResponseDto);
  }

  /**
   * Retrieves a list of all students currently in the system.
   * Corresponds to HTTP GET /api/students.
   *
   * @return a {@link List} of {@link StudentResponseDto} objects. The list will
   *     be empty if no students exist. Spring Boot defaults to an HTTP 200 (OK)
   *     response.
   */
  @GetMapping
  public List<StudentResponseDto> getAllStudents() {
    return studentService.getAllStudents();
  }
}
