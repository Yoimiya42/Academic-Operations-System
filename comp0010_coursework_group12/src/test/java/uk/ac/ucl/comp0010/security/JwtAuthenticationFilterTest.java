package uk.ac.ucl.comp0010.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import uk.ac.ucl.comp0010.service.impl.UserDetailsServiceImpl;
import uk.ac.ucl.comp0010.util.JwtUtil;

class JwtAuthenticationFilterTest {

  private final JwtUtil jwtUtil = mock(JwtUtil.class);
  private final UserDetailsServiceImpl userDetailsService =
      mock(UserDetailsServiceImpl.class);

  private final JwtAuthenticationFilter filter =
      new JwtAuthenticationFilter(jwtUtil, userDetailsService);

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void testDoFilterInternal_notAuthenticatedWhenNoHeader() throws ServletException, IOException {
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    verify(chain).doFilter(request, response);
    verifyNoInteractions(jwtUtil, userDetailsService);
  }

  @Test
  void testDoFilterInternal_authenticatedWhenValidToken()
      throws ServletException, IOException {
    String token = "mockToken";
    String username = "username";

    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Authorization", "Bearer " + token);

    MockHttpServletResponse response = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    when(jwtUtil.extractUsername(token)).thenReturn(username);

    UserDetails userDetails = User.withUsername(username)
        .password("12345678")
        .roles("STUDENT")
        .build();

    when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
    when(jwtUtil.isTokenValid(token, userDetails)).thenReturn(true);

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
    assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
        .isEqualTo(userDetails);

    verify(chain).doFilter(request, response);
  }

  @Test
  void testDoFilterInternal_notAuthenticatedWhenInvalidToken()
      throws ServletException, IOException {
    String token = "invalidToken";
    String username = "username";

    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Authorization", "Bearer " + token);

    MockHttpServletResponse response = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    when(jwtUtil.extractUsername(token)).thenReturn(username);

    UserDetails userDetails = User.withUsername(username)
        .password("12345678")
        .roles("STUDENT")
        .build();

    when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
    when(jwtUtil.isTokenValid(token, userDetails)).thenReturn(false);

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    verify(chain).doFilter(request, response);
  }

  @Test
  void testDoFilterInternal_tokenFromRequestParameter()
      throws ServletException, IOException {
    String token = "paramToken";
    String username = "userFromParam";

    MockHttpServletRequest request = new MockHttpServletRequest();

    request.setParameter("token", token);

    MockHttpServletResponse response = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    when(jwtUtil.extractUsername(token)).thenReturn(username);

    UserDetails userDetails = User.withUsername(username)
        .password("password")
        .roles("STUDENT")
        .build();

    when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
    when(jwtUtil.isTokenValid(token, userDetails)).thenReturn(true);

    filter.doFilter(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();

    verify(chain).doFilter(request, response);
  }

}