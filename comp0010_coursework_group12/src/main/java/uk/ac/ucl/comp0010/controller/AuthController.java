package uk.ac.ucl.comp0010.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.common.Result;
import uk.ac.ucl.comp0010.dto.LoginRequestDto;
import uk.ac.ucl.comp0010.dto.LoginResponseDto;
import uk.ac.ucl.comp0010.util.JwtUtil;

/**
 * Handle authentication endpoints such as login.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtUtil;

  public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
    this.authenticationManager = authenticationManager;
    this.jwtUtil = jwtUtil;
  }

  /**
   * Authentication a user based on the provided login credentials
   * and returns a JWT token if authentication is successful.
   *
   * @param loginRequestDto the login credentials submitted by the client
   * @return                a 200 OK response containing a JWT token wrapped in {@link Result}
   */
  @PostMapping("/login")
  public ResponseEntity<Result<LoginResponseDto>> login(
      @RequestBody LoginRequestDto loginRequestDto) {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            loginRequestDto.getUsername(),
            loginRequestDto.getPassword())
    );
    UserDetails userDetails = (UserDetails) authentication.getPrincipal();
    String token = jwtUtil.generateToken(userDetails);
    String role = jwtUtil.extractRole(token);
    return ResponseEntity
        .status(HttpStatus.OK)
        .body(Result.success(new LoginResponseDto(token, role, loginRequestDto.getUsername())));
  }
}