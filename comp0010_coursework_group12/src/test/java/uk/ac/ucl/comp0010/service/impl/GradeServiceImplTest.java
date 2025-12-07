package uk.ac.ucl.comp0010.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.exception.ResourceAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.GradeRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;

class GradeServiceImplTest {

  @Mock
  private GradeRepository gradeRepository;

  @Mock
  private StudentRepository studentRepository;

  @Mock
  private ModuleRepository moduleRepository;

  @InjectMocks
  private GradeServiceImpl gradeService;

  private Student student;
  private Student student2;
  private Module module;
  private Module module2;
  private Grade grade;
  private Grade grade2;

  private GradeRequestDto gradeRequestDto;
  private GradeResponseDto expectedResponseDto;

  @BeforeEach
  void setUp() throws NoSuchFieldException, IllegalAccessException {
    MockitoAnnotations.openMocks(this);

    student = new Student(
        42L, "Fangming", "Luan", "Yoimiya", "yoimiyacyy@gamil.com");
    student2 = new Student(
        77L, "Xinming", "Xu", "Cecelia", "ceceliaxxm@gmail.com");
    module = new Module("Software Engineering", "COMP0010", true);
    module2 = new Module("Logic", "COMP0009", true);

    student.registerModule(module, LocalDate.now(), "A");

    grade = createGradeEntity(student, module, 10L, 99);
    grade2 = createGradeEntity(student2, module2, 20L, 100);

    gradeRequestDto = new GradeRequestDto(
        student.getId(),
        module.getCode(),
        grade.getScore()
    );

    expectedResponseDto = new GradeResponseDto(
        grade.getId(),
        grade.getScore(),
        student.getId(),
        student.getFirstName() + " " + student.getLastName(),
        module.getCode(),
        module.getName()
    );
  }

  private Grade createGradeEntity(Student student, Module module, Long gradeId, Integer score)
      throws IllegalAccessException, NoSuchFieldException {
    Grade grade = new Grade(score, module);
    Field idField = Grade.class.getDeclaredField("id");
    idField.setAccessible(true);
    idField.set(grade, gradeId);
    student.addGrade(grade);
    return grade;
  }
  @Test
  void testCreateGrade_Success() {

    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.of(module));
    when(gradeRepository.findByStudentIdAndModuleCode(
        student.getId(), module.getCode())).thenReturn(Optional.empty());

    when(gradeRepository.save(any(Grade.class))).thenReturn(grade);

    GradeResponseDto responseDto = gradeService.createGrade(gradeRequestDto);

    assertNotNull(responseDto);
    assertEquals(expectedResponseDto.getGradeId(), responseDto.getGradeId());
    assertEquals(expectedResponseDto.getScore(), responseDto.getScore());
    assertEquals(expectedResponseDto.getStudentId(), responseDto.getStudentId());
    assertEquals(expectedResponseDto.getModuleCode(), responseDto.getModuleCode());

    verify(gradeRepository, times(1)).save(any(Grade.class));

    assertTrue(student.getGrades().contains(grade));
  }

//  @Test
//  void testCreateGrade_OutOfRangeScore_ThrowsIllegalArgumentException() {
//    GradeRequestDto req = new GradeRequestDto(student.getId(), module.getCode(), 999);
//
//    assertThrows(IllegalArgumentException.class, () -> gradeService.createGrade(req),
//        "Score must be between 0 and 100");
//
//    verifyNoInteractions(studentRepository, moduleRepository, gradeRepository);
//  }

  @Test
  void testCreateGrade_StudentNotFound_ThrowsResourceNotFoundException() {
    when(studentRepository.findById(student.getId())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.createGrade(gradeRequestDto);
    }, "Student 1 not found");

    verify(moduleRepository, never()).findById(anyString());
    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void testCreateGrade_ModuleNotFound_ThrowsResourceNotFoundException() {

    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.createGrade(gradeRequestDto);
    }, "Module COMP0010 not found");

    verify(gradeRepository, never()).findByStudentIdAndModuleCode(anyLong(),
        anyString());
    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void testCreateGrade_DuplicateGrade_ThrowsDuplicateResourceException()
      throws NoSuchFieldException, IllegalAccessException {

    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.of(module));

    Grade existingGrade = new Grade(60, module);
    Field idField = Grade.class.getDeclaredField("id");
    idField.setAccessible(true);
    idField.set(existingGrade, 11L);
    student.addGrade(existingGrade);
    when(gradeRepository.findByStudentIdAndModuleCode(student.getId(), module.getCode()))
        .thenReturn(Optional.of(existingGrade));

    assertThrows(ResourceAlreadyExistsException.class, () -> {
      gradeService.createGrade(gradeRequestDto);
    }, "Grade already exists for student 1 and module COMP0010");

    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void testCreateGrade_ShouldSucceed_WhenStudentIsRegistered() {

    student.registerModule(module, LocalDate.now(), "A");

    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.of(module));
    when(gradeRepository.findByStudentIdAndModuleCode(
        student.getId(), module.getCode())).thenReturn(Optional.empty());
    when(gradeRepository.save(any(Grade.class))).thenReturn(grade);

    GradeResponseDto responseDto = gradeService.createGrade(gradeRequestDto);

    assertNotNull(responseDto);
    assertEquals(expectedResponseDto.getGradeId(), responseDto.getGradeId());
    assertEquals(expectedResponseDto.getScore(), responseDto.getScore());
    assertEquals(expectedResponseDto.getStudentId(), responseDto.getStudentId());
    assertEquals(expectedResponseDto.getModuleCode(), responseDto.getModuleCode());

    verify(gradeRepository, times(1)).save(any(Grade.class));
  }

  @Test
  void testCreateGrade_ShouldThrowException_WhenStudentNotRegistered() {

    student.getRegistrations().clear();

    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.of(module));

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.createGrade(gradeRequestDto);
    });

    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void testReadGrade_Success() {
    when(gradeRepository.findById(grade.getId())).thenReturn(Optional.of(grade));

    GradeResponseDto gradeResponseDto = gradeService.readGrade(grade.getId());

    assertNotNull(gradeResponseDto);
    assertEquals(expectedResponseDto.getGradeId(), gradeResponseDto.getGradeId());
    assertEquals(expectedResponseDto.getScore(), gradeResponseDto.getScore());
    assertEquals(expectedResponseDto.getStudentId(), gradeResponseDto.getStudentId());
    assertEquals(expectedResponseDto.getModuleCode(), gradeResponseDto.getModuleCode());
    verify(gradeRepository, times(1)).findById(grade.getId());
  }

  @Test
  void testReadGrade_ThrowsResourceNotFoundException() {
    when(gradeRepository.findById(anyLong())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.readGrade(999L);
    }, "Grade not found");
  }

  @Test
  void testUpdateGrade_Success() {
    when(gradeRepository.findById(grade.getId())).thenReturn(Optional.of(grade));
    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.of(module));
    when(gradeRepository.findByStudentIdAndModuleCode(
        student.getId(), module.getCode())).thenReturn(Optional.of(grade));
    when(gradeRepository.save(any(Grade.class))).thenReturn(grade);
    Integer newScore = 100;
    grade.setScore(newScore);

    GradeRequestDto anotherRequestDto = new GradeRequestDto(
        student.getId(),
        module.getCode(),
        newScore
    );

    GradeResponseDto updatedGradeResponseDto = gradeService.updateGrade(
        grade.getId(), anotherRequestDto);

    assertNotNull(updatedGradeResponseDto);
    assertEquals(newScore, updatedGradeResponseDto.getScore());
    assertEquals(student.getId(), updatedGradeResponseDto.getStudentId());
    assertEquals(module.getCode(), updatedGradeResponseDto.getModuleCode());
    assertEquals(newScore, grade.getScore());
    verify(gradeRepository, times(1)).findById(grade.getId());
    verify(gradeRepository, times(1)).save(grade);
  }

  @Test
  void testUpdateGrade_DuplicateGrade_ThrowsDuplicateResourceException()
      throws NoSuchFieldException, IllegalAccessException {
    Integer newScore = 100;

    GradeRequestDto anotherRequestDto = new GradeRequestDto(
        student.getId(),
        module.getCode(),
        newScore
    );

    when(gradeRepository.findById(grade.getId())).thenReturn(Optional.of(grade));
    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.of(module));

    Grade otherGrade = new Grade(70, module);
    Field idField = Grade.class.getDeclaredField("id");
    idField.setAccessible(true);
    idField.set(otherGrade, 11L);
    student.addGrade(otherGrade);
    when(gradeRepository.findByStudentIdAndModuleCode(student.getId(), module.getCode()))
        .thenReturn(Optional.of(otherGrade));

    assertThrows(ResourceAlreadyExistsException.class, () -> {
      gradeService.updateGrade(grade.getId(), anotherRequestDto);
    }, "Grade already exists for student 1 and module COMP0010");

    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void testDeleteGrade_Success() {
    when(gradeRepository.findById(grade.getId())).thenReturn(Optional.of(grade));
    doNothing().when(gradeRepository).deleteById(grade.getId());

    gradeService.deleteGrade(grade.getId());

    verify(gradeRepository, times(1)).deleteById(grade.getId());

    assertFalse(student.getGrades().contains(grade));
  }

  @Test
  void testDeleteGrade_ThrowsResourceNotFoundException() {
    when(gradeRepository.findById(anyLong())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.deleteGrade(999L);
    }, "Grade not found");

    verify(gradeRepository, never()).deleteById(anyLong());
  }

  @Test
  void testListAllGrades_Success() {
    List<Grade> grades = List.of(grade, grade2);
    when(gradeRepository.findAll()).thenReturn(grades);

    List<GradeResponseDto> gradeResponseDtos = gradeService.listAllGrades();

    assertFalse(gradeResponseDtos.isEmpty());
    assertEquals(2, gradeResponseDtos.size());

    assertEquals(99, gradeResponseDtos.get(0).getScore());
    assertEquals(100, gradeResponseDtos.get(1).getScore());
    assertEquals(student.getId(), gradeResponseDtos.get(0).getStudentId());
    assertEquals(module.getCode(), gradeResponseDtos.get(0).getModuleCode());
    verify(gradeRepository, times(1)).findAll();
  }



  @Test
  void listAllGrades_EmptyList_ReturnsEmptyList() {
    when(gradeRepository.findAll()).thenReturn(List.of());

    List<GradeResponseDto> results = gradeService.listAllGrades();

    assertTrue(results.isEmpty());
    verify(gradeRepository, times(1)).findAll();
  }

  @Test
  void listGradesByStudent_Success_ReturnsStudentGrades() {
    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(gradeRepository.findAllByStudentId(student.getId())).thenReturn(List.of(grade));

    List<GradeResponseDto> results = gradeService.listGradesByStudent(student.getId());

    assertFalse(results.isEmpty());
    assertEquals(1, results.size());
    assertEquals(99, results.getFirst().getScore());
    assertEquals("COMP0010", results.getFirst().getModuleCode());
    assertEquals("Software Engineering", results.getFirst().getModuleName());

    verify(studentRepository, times(1)).findById(student.getId());
    verify(gradeRepository, times(1)).findAllByStudentId(student.getId());
  }

  @Test
  void listGradesByStudent_StudentNotFound_ThrowsResourceNotFoundException() {
    when(studentRepository.findById(student.getId())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.listGradesByStudent(student.getId());
    }, "Student 42 not found");

    verify(gradeRepository, never()).findAllByStudentId(anyLong());
  }

  @Test
  void listGradesByModule_Success_ReturnsModuleGrades() {

    when(moduleRepository.findById(module2.getCode())).thenReturn(Optional.of(module2));

    when(gradeRepository.findAllByModuleCode(module2.getCode())).thenReturn(List.of(grade2));

    List<GradeResponseDto> results = gradeService.listGradesByModule(module2.getCode());

    assertFalse(results.isEmpty());
    assertEquals(1, results.size());
    assertEquals(100, results.getFirst().getScore());
    assertEquals("Xinming Xu", results.getFirst().getStudentName());

    verify(moduleRepository, times(1)).findById(module2.getCode());
    verify(gradeRepository, times(1)).findAllByModuleCode(module2.getCode());
  }

  @Test
  void listGradesByModule_ModuleNotFound_ThrowsResourceNotFoundException() {
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.listGradesByModule(module.getCode());
    }, "Module COMP0010 not found");

    verify(gradeRepository, never()).findAllByModuleCode(anyString());
  }

  @Test
  void testCreateGrade_NullScore_ThrowsIllegalArgumentException() {
    GradeRequestDto req = new GradeRequestDto(student.getId(), module.getCode(), null);

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      gradeService.createGrade(req);
    });

    assertEquals("Score cannot be null", exception.getMessage());
    verifyNoInteractions(gradeRepository);
  }

  @Test
  void testCreateGrade_NegativeScore_ThrowsIllegalArgumentException() {
    GradeRequestDto req = new GradeRequestDto(student.getId(), module.getCode(), -5);

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      gradeService.createGrade(req);
    });

    assertEquals("Score must be between 0 and 100", exception.getMessage());
    verifyNoInteractions(gradeRepository);
  }

  @Test
  void testCreateGrade_ScoreGreaterThan100_ThrowsIllegalArgumentException() {
    GradeRequestDto req = new GradeRequestDto(student.getId(), module.getCode(), 101);

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      gradeService.createGrade(req);
    });

    assertEquals("Score must be between 0 and 100", exception.getMessage());
    verifyNoInteractions(gradeRepository);
  }

  @Test
  void testListGradesByUsername_Success() {
    String username = student.getUserName();
    when(gradeRepository.findAllByStudentUserName(username)).thenReturn(List.of(grade));

    List<GradeResponseDto> results = gradeService.listGradesByUsername(username);

    assertNotNull(results);
    assertEquals(1, results.size());
    assertEquals(grade.getScore(), results.get(0).getScore());
    assertEquals(grade.getStudent().getUserName(), username);

    verify(gradeRepository, times(1)).findAllByStudentUserName(username);
  }

  @Test
  void testListGradesByUsername_NoGradesFound_ReturnsEmptyList() {
    String username = "unknownUser";
    when(gradeRepository.findAllByStudentUserName(username)).thenReturn(List.of());

    List<GradeResponseDto> results = gradeService.listGradesByUsername(username);

    assertNotNull(results);
    assertTrue(results.isEmpty());

    verify(gradeRepository, times(1)).findAllByStudentUserName(username);
  }

}