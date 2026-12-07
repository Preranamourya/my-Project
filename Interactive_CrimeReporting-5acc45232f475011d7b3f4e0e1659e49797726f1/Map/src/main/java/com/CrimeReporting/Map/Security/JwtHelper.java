package com.CrimeReporting.Map.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component  // ✅ Spring-managed bean for @Value injection
public class JwtHelper {
    public static final long JWT_TOKEN_VALIDITY = 5 * 60 * 60 * 1000L; // ✅ Fixed: milliseconds, 5 hours

    @Value("${app.jwt.secret:SecureRandomSecretKeyForHS512MustBe64PlusBytesLongEnoughForSecurity}") // ✅ Configurable
    private String secret;

    // 🔐 Generate secure signing key (≥512 bits for HS512)
    private SecretKey getSigningKey() {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 64) {
            throw new IllegalArgumentException("JWT secret must be ≥64 bytes for HS512");
        }
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); // ✅ UTF-8, SecretKey
    }

    // 🔍 Retrieve username from token
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    // 🎭 Retrieve roles/ authorities from token
    public String getRolesFromToken(String token) {
        return getClaimFromToken(token, claims -> claims.get("roles", String.class));
    }

    // ⏰ Retrieve expiration date from token
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    // 🧠 Generic method to get any claim (with validation)
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    // 🔐 Get all claims from token (with exception handling)
    private Claims getAllClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JWT token: " + e.getMessage());
        }
    }

    // ❌ Check if token expired
    private Boolean isTokenExpired(String token) {
        try {
            final Date expiration = getExpirationDateFromToken(token);
            return expiration.before(new Date());
        } catch (Exception e) {
            return true; // Invalid token treated as expired
        }
    }

    // 🚀 Generate token with custom claims & roles
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // ✅ Add roles/authorities as custom claim
        claims.put("roles", userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(",")));
        // Add more claims: claims.put("userId", userDetails.getId()); etc.
        return doGenerateToken(claims, userDetails.getUsername());
    }

    // 🏗️ Build token
    private String doGenerateToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY))
                .signWith(getSigningKey(), io.jsonwebtoken.SignatureAlgorithm.HS512)
                .compact();
    }

    // ✅ Enhanced validation
    public Boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = getUsernameFromToken(token);
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (Exception e) {
            return false;
        }
    }
}