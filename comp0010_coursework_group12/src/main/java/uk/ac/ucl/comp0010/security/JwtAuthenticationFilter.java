package uk.ac.ucl.comp0010.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import uk.ac.ucl.comp0010.util.JwtUtil;

/**
 * A custom Spring Security filter responsible for processing JSON Web Tokens (JWTs)
 * for authentication in incoming HTTP requests. This filter extends {@link OncePerRequestFilter}
 * to ensure that the filtration logic is executed only once per request.
 *
 * @author Fangming Luan
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtUtil jwtUtil;
  private final UserDetailsService userDetailsService;

  public JwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
    this.jwtUtil = jwtUtil;
    this.userDetailsService = userDetailsService;
  }

  /**
   * Checks if a token exists and if the current {@link SecurityContextHolder}
   * does not already have an authentication object. If conditions are met, extracts the username
   * from the token and loads the {@link UserDetails} using the {@link UserDetailsService}.
   * Validates the token against the loaded user details(checking for expiration, signature, etc.)
   * If the token is valid, creates a {@link UsernamePasswordAuthenticationToken},
   * sets the request details, and stores it in the {@link SecurityContextHolder},
   * thereby authenticating the user.
   * Continues the filter chain execution.
   *
   * @param request The HTTP request.
   * @param response The HTTP response.
   * @param filterChain The filter chain.
   * @throws ServletException If a servlet-specific error occurs during processing.
   * @throws IOException If an I/O error occurs during processing.
   */
  @Override
  protected void doFilterInternal(HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain)
      throws ServletException, IOException {

    String token = resolveToken(request);
    if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
      String username = jwtUtil.extractUsername(token);
      UserDetails userDetails =
          userDetailsService.loadUserByUsername(username);

      if (jwtUtil.isTokenValid(token, userDetails)) {

        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities());

        authentication.setDetails(
            new WebAuthenticationDetailsSource()
                .buildDetails(request));

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);
      }
    }

    filterChain.doFilter(request, response);
  }

  /**
   * Resolves and extracts the JWT token from the HTTP request header.
   *
   * @param request The HTTP request which may contain the JWT in its header.
   * @return The extracted JWT token, or null if the header is missing or improperly formatted.
   */
  private String resolveToken(HttpServletRequest request) {
    String header = request.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      return header.substring(7);
    }

    String tokenParam = request.getParameter("token");
    if (tokenParam != null && !tokenParam.isEmpty()) {
      return tokenParam;
    }
    return null;
  }

}
