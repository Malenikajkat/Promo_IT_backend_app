package org.malenikajkat.promo.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Properties;

public class JwtUtil {
    private static final SecretKey KEY;
    private static final long EXPIRATION;

    static {
        Properties props = PropertiesLoader.load("application.properties");
        String secret = props.getProperty("jwt.secret", "this_is_a_strong_32_char_secret!");
        String expirationStr = props.getProperty("jwt.expiration", "86400000");
        EXPIRATION = Long.parseLong(expirationStr);
        KEY = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public static String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(KEY).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public static String extractUsername(String token) {
        return parseToken(token).getSubject();
    }

    public static String extractRole(String token) {
        return parseToken(token).get("role", String.class);
    }
}