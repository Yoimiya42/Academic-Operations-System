package uk.ac.ucl.comp0010.controller;

import org.springframework.http.ResponseEntity;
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

  private final UserDetailsService userDetailsService;
  private final JwtUtil jwtUtil;

  public AuthController(UserDetailsService userDetailsService, JwtUtil jwtUtil) {
    this.userDetailsService = userDetailsService;
    this.jwtUtil = jwtUtil;
  }

  @PostMapping("/login")
  public ResponseEntity<Result<LoginResponseDto>> login(
      @RequestBody LoginRequestDto loginRequestDto) {
    return null;
  }
}