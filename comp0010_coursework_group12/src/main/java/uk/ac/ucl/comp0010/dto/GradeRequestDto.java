package uk.ac.ucl.comp0010.dto;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data transfer object representing the payload required to create or update
 * a grade record in the system. This DTO is sent from the client to the server.
 *
 * @author Fangming Luan
 */

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class GradeRequestDto {

  @NotNull
  private Long studentId;

  @NotBlank
  private String moduleCode;

  @NotNull (message = "Score cannot be null")
  @Min(value = 0, message = "Score must be at least 0")
  @Max(value = 100, message = "Score must be at most 100")
  private Integer score;
}
