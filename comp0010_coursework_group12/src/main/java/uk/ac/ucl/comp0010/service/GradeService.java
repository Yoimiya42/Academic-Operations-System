package uk.ac.ucl.comp0010.service;

import java.util.List;
import uk.ac.ucl.comp0010.dto.GradeRequestDTO;
import uk.ac.ucl.comp0010.dto.GradeResponseDTO;

public interface GradeService {

  GradeResponseDTO createGrade(GradeRequestDTO gradeRequestDTO);

  GradeResponseDTO readGrade(Long gradeId);

  void deleteGrade(Long gradeId);

  GradeResponseDTO updateGrade(Long gradeId, GradeRequestDTO gradeRequestDTO);

  List<GradeResponseDTO> listGradesByStudent(Long studentId);

  List<GradeResponseDTO> listGradesByModule(String moduleCode);

  List<GradeResponseDTO> listAllGrades();
}
