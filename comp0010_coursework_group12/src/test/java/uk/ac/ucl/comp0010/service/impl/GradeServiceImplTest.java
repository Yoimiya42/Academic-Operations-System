package uk.ac.ucl.comp0010.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.exception.DuplicateResourceException;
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
  private Module module;
  private Grade grade;

  private GradeRequestDto gradeRequestDto;
  private GradeResponseDto expectedResponseDto;

  @BeforeEach
  void setUp() throws NoSuchFieldException, IllegalAccessException {
    MockitoAnnotations.openMocks(this);

    student = new Student(42L, "Fangming", "Luan", "Yoimiya", "yoimiyacyy@gamil.com");

    module = new Module("Software Engineering", "COMP0010", true);

    grade = new Grade(99, module);
    Field idField = Grade.class.getDeclaredField("id");
    idField.setAccessible(true);
    idField.set(grade, 10L);
    student.addGrade(grade);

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

  @Test
  void createGrade_StudentNotFound_ThrowsResourceNotFoundException() {
    when(studentRepository.findById(student.getId())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.createGrade(gradeRequestDto);
    }, "Student 1 not found");

    verify(moduleRepository, never()).findById(anyString());
    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void createGrade_ModuleNotFound_ThrowsResourceNotFoundException() {

    when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
    when(moduleRepository.findById(module.getCode())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.createGrade(gradeRequestDto);
    }, "Module COMP0010 not found");

    verify(gradeRepository, never()).findByStudentIdAndModuleCode(anyLong(),
        anyString()); // 确保 ensureUnique 未被调用
    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void createGrade_DuplicateGrade_ThrowsDuplicateResourceException()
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

    assertThrows(DuplicateResourceException.class, () -> {
      gradeService.createGrade(gradeRequestDto);
    }, "Grade already exists for student 1 and module COMP0010");

    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void readGrade_Success() {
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
  void readGrade_ThrowsResourceNotFoundException() {
    when(gradeRepository.findById(anyLong())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.readGrade(999L);
    }, "Grade not found");
  }

  @Test
  void updateGrade_Success() {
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
  void updateGrade_DuplicateGrade_ThrowsDuplicateResourceException()
      throws NoSuchFieldException, IllegalAccessException {
    Integer newScore = 100;

    GradeRequestDto anotherRequestDto = new GradeRequestDto(
        student.getStudentId(),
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

    assertThrows(DuplicateResourceException.class, () -> {
      gradeService.updateGrade(grade.getId(), anotherRequestDto);
    }, "Grade already exists for student 1 and module COMP0010");

    verify(gradeRepository, never()).save(any(Grade.class));
  }

  @Test
  void deleteGrade_Success() {

    when(gradeRepository.findById(grade.getId())).thenReturn(Optional.of(grade));
    doNothing().when(gradeRepository).deleteById(grade.getId());

    gradeService.deleteGrade(grade.getId());

    verify(gradeRepository, times(1)).deleteById(grade.getId());

    assertFalse(student.getGrades().contains(grade));
  }

  @Test
  void deleteGrade_ThrowsResourceNotFoundException() {

    when(gradeRepository.findById(anyLong())).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
      gradeService.deleteGrade(999L);
    }, "Grade not found");

    verify(gradeRepository, never()).deleteById(anyLong());
  }

}