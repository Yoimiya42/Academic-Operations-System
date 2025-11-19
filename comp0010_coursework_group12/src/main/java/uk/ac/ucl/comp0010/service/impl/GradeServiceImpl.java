package uk.ac.ucl.comp0010.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.dto.GradeRequestDTO;
import uk.ac.ucl.comp0010.dto.GradeResponseDTO;
import uk.ac.ucl.comp0010.service.GradeService;

@Service
@Transactional
public class GradeServiceImpl implements GradeService {

  @Override
  public GradeResponseDTO createGrade(GradeRequestDTO gradeRequestDTO) {
    return null;
  }

  @Override
  public GradeResponseDTO readGrade(Long gradeId) {
    return null;
  }

  @Override
  public void deleteGrade(Long gradeId) {

  }

  @Override
  public GradeResponseDTO updateGrade(Long gradeId, GradeRequestDTO gradeRequestDTO) {
    return null;
  }

  @Override
  public List<GradeResponseDTO> listGradesByStudent(Long studentId) {
    return List.of();
  }

  @Override
  public List<GradeResponseDTO> listGradesByModule(String moduleCode) {
    return List.of();
  }

  @Override
  public List<GradeResponseDTO> listAllGrades() {
    return List.of();
  }
}
