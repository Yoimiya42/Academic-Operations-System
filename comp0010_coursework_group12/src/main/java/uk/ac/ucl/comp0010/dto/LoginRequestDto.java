package uk.ac.ucl.comp0010.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object representing the request payload for
 * user login. This object is sent from the client to the authentication
 * endpoint containing the user's login credentials.
 *
 * @author Fangming Luan
 */
@AllArgsConstructor
@Getter
@Setter
public class LoginRequestDto {
  private String username;
  private String password;
}
