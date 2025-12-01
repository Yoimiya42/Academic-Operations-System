package uk.ac.ucl.comp0010.controller;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.web.servlet.MockMvc;

import uk.ac.ucl.comp0010.config.TestSecurityConfig;
import uk.ac.ucl.comp0010.util.JwtUtil;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(TestSecurityConfig.class)
@EnableAutoConfiguration(exclude = { SecurityAutoConfiguration.class,
    SecurityFilterAutoConfiguration.class })
class AuthControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private AuthenticationManager authenticationManager;

  @Autowired
  private JwtUtil jwtUtil;

  @BeforeEach
  void setUp() {
    reset(authenticationManager, jwtUtil);
  }

  @TestConfiguration
  static class TestConfig {
    @Bean
    public AuthenticationManager authenticationManager() {
      return mock(AuthenticationManager.class);
    }

    @Bean
    public JwtUtil jwtUtil() {
      return mock(JwtUtil.class);
    }
  }

  @Test
  void login_WhenValidCredentials_ReturnsTokenInResultWrapper() throws Exception {
    Authentication mockAuth = mock(Authentication.class);
    User mockUserDetails =
        new User("username", "encryptedPwd", Collections.emptyList());

    when(authenticationManager.authenticate(any()))
        .thenReturn(mockAuth);
    when(mockAuth.getPrincipal()).thenReturn(mockUserDetails);

    // simulate to generate token
    when(jwtUtil.generateToken(mockUserDetails)).thenReturn("mocked-jwt-token");

    String jsonBody = """
        {
          "username": "alice",
          "password": "password123"
        }
        """;

    mockMvc.perform(post("/auth/login")
            .contentType("application/json")
            .content(jsonBody)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(0))
        .andExpect(jsonPath("$.data.token").value("mocked-jwt-token"));

    verify(authenticationManager, times(1)).authenticate(any());
    verify(jwtUtil, times(1)).generateToken(mockUserDetails);
  }

}