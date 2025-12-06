package uk.ac.ucl.comp0010.service;

import java.util.List;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.exception.ResourceAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Grade;

/**
 * Defines the contract for CRUD operations on {@link Grade} entities.
 * and listing grades based on various criteria.
 *
 * @author Fangming Luan
 */
public interface GradeService {

  /**
   * Creates a new grade based on the provided data.
   *
   * @param gradeRequestDto The DTO containing the grade details (student ID, module code, score).
   * @return A DTO representing the newly created grade.
   * @throws ResourceNotFoundException if the student or module is not found.
   * @throws ResourceAlreadyExistsException if a grade already exists.
   */
  GradeResponseDto createGrade(GradeRequestDto gradeRequestDto);

  /**
   * Retrieves a specific grade by its unique ID.
   *
   * @param gradeId The unique ID of the grade to retrieve.
   * @return A DTO representing the retrieved grade.
   * @throws ResourceNotFoundException if the grade with the given ID is not found.
   */
  GradeResponseDto readGrade(Long gradeId);

  /**
   * Updates an existing grade identified by its ID with new details.
   *
   * @param gradeId The unique ID of the grade to update.
   * @param gradeRequestDto The DTO containing the updated grade details.
   * @return A DTO representing the updated grade.
   * @throws ResourceNotFoundException if the grade, student, or module is not found.
   * @throws ResourceAlreadyExistsException if the update would create a duplicate grade entry.
   */
  GradeResponseDto updateGrade(Long gradeId, GradeRequestDto gradeRequestDto);

  /**
   * Deletes a grade identified by its unique ID.
   *
   * @param gradeId The unique ID of the grade to delete.
   * @throws ResourceNotFoundException if the grade with the given ID is not found.
   */
  void deleteGrade(Long gradeId);

  /**
   * Retrieves a list of all grades in the system.
   *
   * @return A list of all GradeResponseDto objects.
   */
  List<GradeResponseDto> listAllGrades();

  /**
   * Retrieves a list of all grades for a specific student.
   *
   * @param studentId The unique ID of the student.
   * @return A list of GradeResponseDto objects for the student.
   * @throws ResourceNotFoundException if the student is not found.
   */
  List<GradeResponseDto> listGradesByStudent(Long studentId);

  /**
   * Retrieves a list of all grades for a specific module.
   *
   * @param moduleCode The unique code of the module.
   * @return A list of GradeResponseDto objects for the module.
   * @throws ResourceNotFoundException if the module is not found.
   */
  List<GradeResponseDto> listGradesByModule(String moduleCode);

  /**
   * Retrieves a list of all grades for a specific username of student.
   *
   * @param username The unique username of Student.
   * @return A list of GradeResponseDto objects for the student.
   */
  List<GradeResponseDto> listGradesByUsername(String username);
}
