package com.slackclone.util; 

import com.slackclone.config.AppConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.nio.charset.StandardCharsets;

public class JwtUtil {

    private static final String SECRET = AppConfig.getProperty("app.jwt.secret");
    private static final long EXPIRATION_TIME = Long.parseLong(AppConfig.getProperty("app.jwt.expiration").trim());
    
    // Create a key from the secret property
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    /**
     * Generates a JWT token for the given user ID and username.
     */
    public static String generateToken(String userId, String username) {
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        Date exp = new Date(nowMillis + EXPIRATION_TIME);

        return Jwts.builder()
                .setSubject(userId)
                .claim("username", username)
                .setExpiration(exp)
                .setIssuedAt(now)
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                .compact();

    }

    /**
     * Extracts all claims from a JWT token.
     * @throws io.jsonwebtoken.security.SignatureException if token is tampered
     * @throws ExpiredJwtException if the token is expired
     */
    public static Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY) 
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**

     * Gets the User ID (subject) from the token.

     */
    public static String getUserIdFromToken(String token) {
        try {
            Claims claims = extractClaims(token); 
            return claims.getSubject();
        } catch (Exception e) {
            return null; // Invalid token or expired
        }
    }

    /**
     * Validates if a token is formatually correct and not expired.
     */
    public static boolean validateToken(String token) {
        try {
            Claims claims = extractClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}

