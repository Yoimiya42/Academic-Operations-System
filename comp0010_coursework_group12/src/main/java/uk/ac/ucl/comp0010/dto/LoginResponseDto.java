package uk.ac.ucl.comp0010.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object representing the response payload
 * returned after a successful login operation.
 * This object contains the generated JSON Web Token (JWT)
 * that the client must include in subsequent authenticated requests.
 *
 * @author Fangming Luan
 */
@AllArgsConstructor
@Getter
@Setter
public class LoginResponseDto {
  private String token;
}
