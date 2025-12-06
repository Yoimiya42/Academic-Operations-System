package uk.ac.ucl.comp0010.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.GradeRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;
import uk.ac.ucl.comp0010.service.GradeService;

/**
 * Implementation of the {@link GradeService} interface.
 * Handles the business logic for CRUD operations on {@link Grade} entities, including
 * interaction with repositories and DTO conversions.
 *
 * @author Fangming Luan
 */
@Service
@Transactional
public class GradeServiceImpl implements GradeService {

  private final GradeRepository gradeRepository;
  private final StudentRepository studentRepository;
  private final ModuleRepository moduleRepository;

  /**
   * Constructs a new GradeServiceImpl.
   *
   * @param gradeRepository Repository for Grade entities.
   * @param studentRepository Repository for Student entities.
   * @param moduleRepository Repository for Module entities.
   */
  public GradeServiceImpl(
      GradeRepository gradeRepository,
      StudentRepository studentRepository,
      ModuleRepository moduleRepository) {
    this.gradeRepository = gradeRepository;
    this.studentRepository = studentRepository;
    this.moduleRepository = moduleRepository;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public GradeResponseDto createGrade(GradeRequestDto gradeRequestDto) {
    Integer score = validateScore(gradeRequestDto.getScore());
    Student student = queryStudent(gradeRequestDto.getStudentId());
    Module module = queryModule(gradeRequestDto.getModuleCode());

    ensureRegistered(student, module);

    ensureUnique(null, student.getId(), module.getCode());

    Grade grade = new Grade(score, module);
    student.addGrade(grade);

    return toGradeResponseDto(gradeRepository.save(grade));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public GradeResponseDto readGrade(Long gradeId) {
    return toGradeResponseDto(queryGrade(gradeId));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public GradeResponseDto updateGrade(Long gradeId, GradeRequestDto gradeRequestDto) {
    Integer score = validateScore(gradeRequestDto.getScore());
    Grade grade = queryGrade(gradeId);
    Student student = queryStudent(gradeRequestDto.getStudentId());
    Module module = queryModule(gradeRequestDto.getModuleCode());

    ensureUnique(gradeId, student.getId(), module.getCode());

    grade.setScore(score);

    return toGradeResponseDto(gradeRepository.save(grade));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void deleteGrade(Long gradeId) {
    Grade grade = queryGrade(gradeId);
    Student student = grade.getStudent();
    student.removeGrade(grade);
    gradeRepository.deleteById(gradeId);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<GradeResponseDto> listAllGrades() {
    return gradeRepository.findAll()
        .stream()
        .map(this::toGradeResponseDto)
        .toList();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<GradeResponseDto> listGradesByStudent(Long studentId) {
    queryStudent(studentId);
    return gradeRepository.findAllByStudentId(studentId)
        .stream()
        .map(this::toGradeResponseDto)
        .toList();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<GradeResponseDto> listGradesByModule(String moduleCode) {
    queryModule(moduleCode);
    return gradeRepository.findAllByModuleCode(moduleCode)
        .stream()
        .map(this::toGradeResponseDto)
        .toList();
  }

  private void ensureRegistered(Student student, Module module) {
    boolean isRegistered = student.getRegistrations()
        .stream()
        .anyMatch(registration ->
            registration.getModule().getCode().equals(module.getCode()));

    if (!isRegistered) {
      throw new ResourceNotFoundException(
          ResultCode.REGISTRATION_NOT_FOUND,
          "Student " + student.getId() + " is not registered for module " + module.getCode()
      );
    }
  }

  private Student queryStudent(Long studentId) {
    return studentRepository.findById(studentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            ResultCode.STUDENT_NOT_FOUND, "Student " + studentId + " not found"));
  }

  private Module queryModule(String moduleCode) {
    return moduleRepository.findById(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.MODULE_NOT_FOUND,
            "Module " + moduleCode + " not found"));
  }

  private Grade queryGrade(Long gradeId) {
    return gradeRepository.findById(gradeId)
        .orElseThrow(() -> new ResourceNotFoundException(ResultCode.GRADE_NOT_FOUND));
  }

  private void ensureUnique(Long currentGradeId, Long studentId, String moduleCode) {
    gradeRepository.findByStudentIdAndModuleCode(studentId, moduleCode)
        .filter(grade -> ! grade.getId().equals(currentGradeId))
        .ifPresent(grade -> {
          throw new ResourceAlreadyExistsException(ResultCode.RESOURCE_ALREADY_EXISTS,
              "Grade already exists for student " + studentId + " and module " + moduleCode);
        });
  }

  private Integer validateScore(Integer score) {
    if (score == null) {
      throw new IllegalArgumentException("Score cannot be null");
    }

    if (score < 0 || score > 100) {
      throw new IllegalArgumentException("Score must be between 0 and 100");
    }

    return score;
  }
  
  private GradeResponseDto toGradeResponseDto(Grade grade) {
    Student student = grade.getStudent();
    Module module = grade.getModule();

    return new GradeResponseDto(
        grade.getId(),
        grade.getScore(),
        student.getId(),
        student.getFirstName() + " " + student.getLastName(),
        module.getCode(),
        module.getName()
    );
  }

  @Override
  public List<GradeResponseDto> listGradesByUsername(String username) {
    return gradeRepository.findAllByStudentUserName(username)
        .stream()
        .map(this::toGradeResponseDto)
        .toList();
  }
}
