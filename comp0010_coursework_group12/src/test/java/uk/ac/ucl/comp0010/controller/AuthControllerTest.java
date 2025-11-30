package uk.ac.ucl.comp0010.controller;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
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

  @Test
  void login_WhenAuthenticationFails_Returns4xx() throws Exception {
    when(authenticationManager.authenticate(any()))
        .thenThrow(new RuntimeException("Bad credentials"));

    String jsonBody = """
        {
          "username": "wrong",
          "password": "wrong"
        }
        """;

    mockMvc.perform(post("/auth/login")
            .contentType("appication/json")
            .content(jsonBody))
        .andExpect(status().is4xxClientError());

    verify(authenticationManager, times(1)).authenticate(any());
    verify(jwtUtil, never()).generateToken(any());
  }
}