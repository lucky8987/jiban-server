package com.jiban.server.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtGen {
    public static void main(String[] args) {
        String secret = "jiban-server-jwt-secret-key-must-be-at-least-256-bits-long-for-hs256";
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        String token = Jwts.builder()
                .subject("1")
                .claim("apiKey", "sk-testadmin123456")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 86400000L))
                .signWith(key)
                .compact();

        System.out.println();
        System.out.println("JWT Token:");
        System.out.println(token);
        System.out.println();
    }
}
