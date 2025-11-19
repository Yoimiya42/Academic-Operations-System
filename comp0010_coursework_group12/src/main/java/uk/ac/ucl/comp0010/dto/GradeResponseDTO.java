package uk.ac.ucl.comp0010.dto;


import lombok.Value;


/**
 * Data Transfer Object representing a grade returned to the client.
 * This DTO is used in API responses and contains a flattened view of
 * the grade entity, avoiding direct exposure of JPA entities.
 *
 * @author Fangming Luan
 */

@Value
public class GradeResponseDTO {
  Long gradeId;
  Integer score;

  Long studentId;
  String studentName;

  String moduleCode;
  String moduleName;
}
