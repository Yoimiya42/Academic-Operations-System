package uk.ac.ucl.comp0010.util;

import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;

class JwtUtilTest {

  private JwtUtil jwtUtil;
  private User user;

  @BeforeEach
  void setUp() {
    // Base64-encoded 256-bit key (must be valid for HS256)
    String secret = "c3ByaW5nLWdyYWRlcy1zeXN0ZW0tc2VjcmV0LXNlZWQxMjM0NTY=";

    jwtUtil = new JwtUtil(secret, 3600000); // 1 hour expiration
    user = new User("Yoimiya", "pwd", Collections.emptyList());
  }

  @Test
  void generateToken_ShouldCreateValidJwt() {
    String token = jwtUtil.generateToken(user);
    assertNotNull(token);

    assertEquals("Yoimiya", jwtUtil.extractUsername(token));
  }

  @Test
  void extractRole_ShouldReturnEmptyString_WhenNoAuthorities() {
    String token = jwtUtil.generateToken(user);
    assertEquals("", jwtUtil.extractRole(token));
  }

  @Test
  void isTokenValid_ShouldReturnTrue_ForValidToken() {
    String token = jwtUtil.generateToken(user);
    assertTrue(jwtUtil.isTokenValid(token, user));
  }

  @Test
  void isTokenValid_ShouldReturnFalse_ForDifferentUser() {
    String token = jwtUtil.generateToken(user);
    User otherUser = new User("bob", "pwd", Collections.emptyList());

    assertFalse(jwtUtil.isTokenValid(token, otherUser));
  }

  @Test
  void isTokenValid_ShouldReturnFalse_ForExpiredToken() {
    JwtUtil shortLivedJwt = new JwtUtil(
        "qwertyuiopasdfghjklzxcvbnm123456qwertyuiopasdfghjklzxcvbnm123456",
        1 // expire immediately
    );

    String token = shortLivedJwt.generateToken(user);

    try { Thread.sleep(5); } catch (InterruptedException ignored) {}

    assertThrows(ExpiredJwtException.class,
        () -> shortLivedJwt.isTokenValid(token, user));
  }

  @Test
  void parseClaims_ShouldThrowException_ForTamperedToken() {
    String token = jwtUtil.generateToken(user);

    String corrupted = token.substring(0, token.length() - 2) + "XX";

    assertThrows(SignatureException.class, () -> jwtUtil.extractUsername(corrupted));
  }
}
