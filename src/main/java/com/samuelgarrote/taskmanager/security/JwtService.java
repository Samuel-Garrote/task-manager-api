package com.samuelgarrote.taskmanager.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
  private final String secretKey;

  JwtService(@Value("${jwt.secret}") String secretKey) {
    this.secretKey = secretKey;
  }

  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(secretKey.getBytes());
  }

  public String generateToken(String username) {
    long expirationMs = 1000 * 60 * 60;
    return Jwts.builder()
        .subject(username)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + expirationMs))
        .signWith(getSigningKey())
        .compact();
  }

  // Throws JwtException if the token is invalid or expired
  public String extractUsername(String token) {
    return Jwts.parser()
        .verifyWith(getSigningKey()).build()
        .parseSignedClaims(token).getPayload()
        .getSubject();
  }
}
