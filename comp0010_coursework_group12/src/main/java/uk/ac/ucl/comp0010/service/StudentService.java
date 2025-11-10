package uk.ac.ucl.comp0010.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.dto.StudentCreateDto;
import uk.ac.ucl.comp0010.dto.StudentResponseDto;
import uk.ac.ucl.comp0010.exception.StudentNotFoundException;
import uk.ac.ucl.comp0010.exception.UsernameAlreadyExistsException;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.StudentRepository;

/**
 * Student Service: Add Student and getStudentById and getAllStudents.
 *
 * @author Tianyi
 */
@Service
public class StudentService {

  private final StudentRepository studentRepository;

  /**
   * Constructs a new StudentService with the specified repository.
   * Uses constructor injection for dependency management.
   *
   * @param studentRepository the student repository for data access
   */
  @Autowired
  public StudentService(StudentRepository studentRepository) {
    this.studentRepository = studentRepository;
  }


  /**
   * Creates and saves a new student based on the provided DTO.
   * Validates that the username and ID do not already exist.
   *
   * @param createDto the DTO containing data for the new student
   * @return a DTO representing the newly saved student
   * @throws UsernameAlreadyExistsException if the username is already taken
   * @throws IllegalArgumentException if the ID is null or already exists
   */
  @Transactional
  public StudentResponseDto addStudent(StudentCreateDto createDto) {
    studentRepository.findByUserName(createDto.getUserName())
        .ifPresent(s -> {
          throw new UsernameAlreadyExistsException("Username already exists:"
              + createDto.getUserName());
        });

    if (createDto.getId() == null || studentRepository.existsById(createDto.getId())) {
      throw new IllegalArgumentException("Student ID " + createDto.getId()
          + " is null or already exists.");
    }

    Student newStudent = new Student(
        createDto.getId(),
        createDto.getFirstName(),
        createDto.getLastName(),
        createDto.getUserName(),
        createDto.getEmail()
    );

    Student savedStudent = studentRepository.save(newStudent);

    return new StudentResponseDto(savedStudent);
  }


  /**
   * Retrieves a single student by their unique ID.
   *
   * @param id the ID of the student to retrieve
   * @return a DTO representing the found student
   * @throws StudentNotFoundException if no student is found with the given ID
   */
  @Transactional(readOnly = true)
  public StudentResponseDto getStudentById(Long id) {
    Student student = studentRepository.findById(id)
        .orElseThrow(() -> new StudentNotFoundException("Student Not Found with Id:" + id));

    return new StudentResponseDto(student);
  }


  /**
   * Retrieves a list of all students in the system.
   *
   * @return a List of DTOs representing all students.
   *     Returns an empty list if no students are found.
   */
  @Transactional(readOnly = true)
  public List<StudentResponseDto> getAllStudents() {
    return studentRepository.findAll()
        .stream()
        .map(StudentResponseDto::new)
        .collect(Collectors.toList());
  }

}
