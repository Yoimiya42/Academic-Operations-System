package uk.ac.ucl.comp0010.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import uk.ac.ucl.comp0010.dto.StudentCreateDto;
import uk.ac.ucl.comp0010.dto.StudentResponseDto;
import uk.ac.ucl.comp0010.exception.StudentNotFoundException;
import uk.ac.ucl.comp0010.exception.UsernameAlreadyExistsException;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.StudentRepository;

/**
 * TDD Unit Tests for StudentService.
 * Uses Mockito to isolate the service logic from the repository.
 *
 * @author Tianyi
 *
 */
@ExtendWith(MockitoExtension.class)
public class StudentServiceTest {

  @Mock
  private StudentRepository studentRepository;

  @InjectMocks
  private StudentService studentService;

  private Student testStudent;

  @BeforeEach
  void setUp(){
    testStudent = new Student("James", "Wang", "JamesW", "jw@outlook.com");

    // Use Spring's reflection utility to forcibly assign the value 1L
    // to the private field named "id" inside the testStudent object
    ReflectionTestUtils.setField(testStudent, "id", 1L);
  }

  /**
   * Goal: test method addStudent successfully add student
   */
  @Test
  void testAddStudent_Success() {
    // Arrange: create DTO as input
    StudentCreateDto createDto = new StudentCreateDto(
        1L, "James", "Wang", "JamesW", "jw@outlook.com"
    );

    Student savedStudent = new Student(
        createDto.getId(),
        createDto.getFirstName(),
        createDto.getLastName(),
        createDto.getUserName(),
        createDto.getEmail()
    );

    when(studentRepository.findByUserName(createDto.getUserName())).thenReturn(Optional.empty());
    when(studentRepository.existsById(createDto.getId())).thenReturn(false);

    when(studentRepository.save(any(Student.class))).thenReturn(savedStudent);

    StudentResponseDto resultDto = studentService.addStudent(createDto);

    verify(studentRepository, times(1)).save(any(Student.class));

    assertThat(resultDto).isNotNull();
    assertThat(resultDto.getUserName()).isEqualTo(createDto.getUserName());
    assertThat(resultDto.getId()).isEqualTo(1L);

    ArgumentCaptor<Student> studentArgumentCaptor = ArgumentCaptor.forClass(Student.class);
    verify(studentRepository).save(studentArgumentCaptor.capture());
    Student studentPassedtoSave = studentArgumentCaptor.getValue();

    assertThat(studentPassedtoSave.getFirstName()).isEqualTo(createDto.getFirstName());
    assertThat(studentPassedtoSave.getUserName()).isEqualTo(createDto.getUserName());
  }

  @Test
  void testStudent_ThrowsException_WhenUserNameExists() {
    StudentCreateDto createDto = new StudentCreateDto(
        2L, "New", "User", "JamesW", "nu@outlook.com"
    );

    String existingUsername = testStudent.getUserName();

    when(studentRepository.findByUserName(existingUsername))
        .thenReturn(Optional.of(testStudent));

    assertThatThrownBy(() -> {
      studentService.addStudent(createDto);
    })
        .isInstanceOf(UsernameAlreadyExistsException.class)
        .hasMessageContaining("Username already exists:" + existingUsername);

    // since username exists, no student would be saved in repo
    verify(studentRepository, never()).save(any(Student.class));
  }

  @Test
  void testGetStudentById_Success() {
    when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));

    StudentResponseDto resultDto = studentService.getStudentById(1L);

    assertThat(resultDto).isNotNull();
    assertThat(resultDto.getUserName()).isEqualTo("JamesW");
    assertThat(resultDto.getId()).isEqualTo(1L);
  }

  @Test
  void testGetStudentById_ThrowsException_WhenNotFound() {
    Long id = 99L;
    when(studentRepository.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> {
      studentService.getStudentById(id);
    })
        .isInstanceOf(StudentNotFoundException.class)
        .hasMessageContaining("Student Not Found with Id:" + id);
  }

  @Test
  void testGetAllStudents_ReturnsStudentList() {
    // return a list when findAll()
    Student student2 = new Student("Peter", "Zhang", "PeterZ", "pz@outlook.com");
    ReflectionTestUtils.setField(student2, "id", 2L);
    when(studentRepository.findAll()).thenReturn(List.of(testStudent, student2));

    List<StudentResponseDto> results = studentService.getAllStudents();

    assertThat(results).hasSize(2);
    assertThat(results.get(0).getUserName()).isEqualTo("JamesW");
    assertThat(results.get(1).getUserName()).isEqualTo("PeterZ");
  }

  @Test
  void testGetAllStudents_ReturnsEmptyList() {
    // return an empty list when findAll()
    when(studentRepository.findAll()).thenReturn(Collections.emptyList());

    List<StudentResponseDto> results = studentService.getAllStudents();

    assertThat(results).isEmpty();
  }





}
