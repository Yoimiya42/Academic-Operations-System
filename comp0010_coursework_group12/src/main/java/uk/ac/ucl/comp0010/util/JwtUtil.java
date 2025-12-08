package uk.ac.ucl.comp0010.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * Utility methods for creating and validating JWT tokens.
 *
 * @author Fangming Luan
 */
@Component
public class JwtUtil {

  private final long expirationMs;
  private final String secret;

  public JwtUtil(@Value("${security.jwt.secret}") String secret,
      @Value("${security.jwt.expiration-ms:3600000}") long expirationMs) {
    this.expirationMs = expirationMs;
    this.secret = secret;
  }

  /**
   * Generates a signed JWT token embedding username and role.
   *
   * @param userDetails authenticated user details
   * @return            signed JWT
   */
  public String generateToken(UserDetails userDetails) {
    Instant now = Instant.now();
    String role = userDetails.getAuthorities().stream()
        .findFirst()
        .map(Object::toString)
        .orElse("");

    return Jwts.builder()
        .subject(userDetails.getUsername())
        .claim("role", role)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusMillis(expirationMs)))
        .signWith(getSigningKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  public String extractUsername(String token) {
    return parseClaims(token).getSubject();
  }

  public String extractRole(String token) {
    return parseClaims(token).get("role", String.class);
  }

  /**
   * Validates the token against the provided user details and expiration time.
   *
   * @param token       JWT token
   * @param userDetails current user details
   * @return            true if valid, otherwise false
   */
  public boolean isTokenValid(String token, UserDetails userDetails) {
    Claims claims = parseClaims(token);
    String username = claims.getSubject();
    Date expiration = claims.getExpiration();
    return username.equals(userDetails.getUsername()) && expiration.after(new Date());
  }

  private Claims parseClaims(String token) {
    return Jwts.parser()
        .setSigningKey(getSigningKey())
        .build()
        .parseClaimsJws(token)
        .getPayload();
  }

  private Key getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secret);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public Object validateToken(String invalidToken, String testUsername) {
    return null;
  }
}
