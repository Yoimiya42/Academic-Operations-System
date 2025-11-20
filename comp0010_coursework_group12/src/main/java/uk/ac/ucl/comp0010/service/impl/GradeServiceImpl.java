package uk.ac.ucl.comp0010.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import uk.ac.ucl.comp0010.service.GradeService;

@Service
@Transactional
public class GradeServiceImpl implements GradeService {

  private final GradeRepository gradeRepository;
  private final StudentRepository studentRepository;
  private final ModuleRepository moduleRepository;

  public GradeServiceImpl(
      GradeRepository gradeRepository,
      StudentRepository studentRepository,
      ModuleRepository moduleRepository) {
    this.gradeRepository = gradeRepository;
    this.studentRepository = studentRepository;
    this.moduleRepository = moduleRepository;
  }

  @Override
  public GradeResponseDto createGrade(GradeRequestDto gradeRequestDto) {
    Student student = queryStudent(gradeRequestDto.getStudentId());
    Module module = queryModule(gradeRequestDto.getModuleCode());

    ensureUnique(null, student.getId(), module.getCode());

    Grade grade = new Grade(gradeRequestDto.getScore(), module);
    student.addGrade(grade);

    return toGradeResponseDto(gradeRepository.save(grade));
  }

  @Override
  public GradeResponseDto readGrade(Long gradeId) {
    return toGradeResponseDto(queryGrade(gradeId));
  }

  @Override
  public void deleteGrade(Long gradeId) {

  }

  @Override
  public GradeResponseDto updateGrade(Long gradeId, GradeRequestDto gradeRequestDto) {
    Grade grade = queryGrade(gradeId);
    Student student = queryStudent(gradeRequestDto.getStudentId());
    Module module = queryModule(gradeRequestDto.getModuleCode());

    ensureUnique(gradeId, student.getId(), module.getCode());

    grade.setStudent(student);
    grade.setModule(module);
    grade.setScore(gradeRequestDto.getScore());

    return toGradeResponseDto(gradeRepository.save(grade));
  }

  @Override
  public List<GradeResponseDto> listGradesByStudent(Long studentId) {
    return List.of();
  }

  @Override
  public List<GradeResponseDto> listGradesByModule(String moduleCode) {
    return List.of();
  }

  @Override
  public List<GradeResponseDto> listAllGrades() {
    return List.of();
  }

  private Student queryStudent(Long studentId) {
    return studentRepository.findById(studentId)
        .orElseThrow(() -> new ResourceNotFoundException("Student " + studentId + " not found"));
  }

  private Module queryModule(String moduleCode) {
    return moduleRepository.findById(moduleCode)
        .orElseThrow(() -> new ResourceNotFoundException("Module " + moduleCode + " not found"));
  }

  private Grade queryGrade(Long gradeId) {
    return gradeRepository.findById(gradeId)
        .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));
  }

  private void ensureUnique(Long currentGradeId, Long studentId, String moduleCode) {
    gradeRepository.findByStudentIdAndModuleCode(studentId, moduleCode)
        .filter(grade -> ! grade.getId().equals(currentGradeId))
        .ifPresent(grade -> {
          throw new DuplicateResourceException(
              "Grade already exists for student " + studentId + " and module " + moduleCode);
        });
  }

  private GradeResponseDto toGradeResponseDto(Grade grade) {
    Student student = grade.getStudent();
    Module module = grade.getModule();

    return new GradeResponseDto(
        grade.getId(),
        grade.getScore(),
        student.getStudentId(),
        student.getFirstName() + " " + student.getLastName(),
        module.getCode(),
        module.getName()
    );
  }
}
