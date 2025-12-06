package uk.ac.ucl.comp0010.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import uk.ac.ucl.comp0010.enums.Role;

/**
 * Data Transfer Object representing the response payload
 * returned after a successful login operation.
 * This object contains the generated JSON Web Token (JWT)
 * that the client must include in subsequent authenticated requests.
 *
 * @author Fangming Luan, Tianyi
 */
@AllArgsConstructor
@Getter
public class LoginResponseDto {
  private String token;
  private String role;

  // add username for frontend
  private String username;
}
