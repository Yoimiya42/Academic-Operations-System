package uk.ac.ucl.comp0010.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.util.JwtUtil;

@WebMvcTest(controllers = AuthController.class)
class AuthControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Mock
  private AuthenticationManager authenticationManager;

  @Mock
  private JwtUtil jwtUtil;

  @Test
  void login_WhenValidCredentials_ReturnsTokenInResultWrapper() throws Exception {
  }

  @Test
  void login_WhenAuthenticationFails_Returns4xx() throws Exception {
  }
}