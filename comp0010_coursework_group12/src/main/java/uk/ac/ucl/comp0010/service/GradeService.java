package uk.ac.ucl.comp0010.service;

import java.util.List;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;

public interface GradeService {

  GradeResponseDto createGrade(GradeRequestDto gradeRequestDto);

  GradeResponseDto readGrade(Long gradeId);

  void deleteGrade(Long gradeId);

  GradeResponseDto updateGrade(Long gradeId, GradeRequestDto gradeRequestDto);

  List<GradeResponseDto> listGradesByStudent(Long studentId);

  List<GradeResponseDto> listGradesByModule(String moduleCode);

  List<GradeResponseDto> listAllGrades();
}
