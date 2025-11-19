package uk.ac.ucl.comp0010.dto;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating or updating a grade.
 *
 * @author Fangming Luan
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeRequestDTO {

  @NotNull
  private Long studentId;

  @NotBlank
  private String moduleCode;

  @NotNull
  @Min(0)
  @Max(100)
  private Integer score;
}
