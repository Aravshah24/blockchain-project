package com.cordatrade.platform.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(com.cordatrade.platform.entity.PlatformUser user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("institution", user.getInstitution() != null ? user.getInstitution().getName() : null);
        claims.put("permissions", user.getPermissions());
        claims.put("nodeName", user.getNodeName());
        claims.put("nodeStatus", user.getNodeStatus());
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(user.getEmail())
            .setId(user.getId().toString())
            .setIssuedAt(Date.from(Instant.now()))
            .setExpiration(Date.from(Instant.now().plusSeconds(jwtProperties.accessTokenTtlMinutes() * 60)))
            .signWith(signingKey, SignatureAlgorithm.HS256)
            .compact();
    }

    public String generateRefreshToken(com.cordatrade.platform.entity.PlatformUser user) {
        Instant expiry = Instant.now().plusSeconds(jwtProperties.refreshTokenTtlDays() * 24 * 60 * 60);
        return Jwts.builder()
            .setSubject(user.getEmail())
            .setId(UUID.randomUUID().toString())
            .setIssuedAt(Date.from(Instant.now()))
            .setExpiration(Date.from(expiry))
            .claim("type", "refresh")
            .signWith(signingKey, SignatureAlgorithm.HS256)
            .compact();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getSubject() != null && !claims.getExpiration().before(new Date());
        } catch (Exception ex) {
            return false;
        }
    }

    public Instant extractExpiration(String token) {
        return extractAllClaims(token).getExpiration().toInstant();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(signingKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
}
