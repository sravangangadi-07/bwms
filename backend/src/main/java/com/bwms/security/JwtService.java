package com.bwms.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class JwtService {
  private final SecretKey key; private final long expiryMs;
  public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiry-minutes}") long mins) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes()); this.expiryMs = mins * 60_000;
  }
  public String generate(String username, String role) {
    Date now = new Date();
    return Jwts.builder().subject(username).claim("role", role).issuedAt(now)
        .expiration(new Date(now.getTime() + expiryMs)).signWith(key).compact();
  }
  public String validateAndGetUsername(String token) {
    try { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject(); }
    catch (JwtException | IllegalArgumentException e) { return null; }
  }
}
