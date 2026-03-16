package org.example.backend.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.backend.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    @Value("${aicomic.jwt.secret:change_me}")
    private String secret;

    @Value("${aicomic.jwt.expSeconds:604800}")
    private long expSeconds;

    private Key getKey() {
        String v = secret == null ? "" : secret.trim();
        byte[] keyBytes;
        if (v.startsWith("base64:")) {
            keyBytes = Decoders.BASE64.decode(v.substring(7));
        } else {
            keyBytes = v.getBytes(StandardCharsets.UTF_8);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generate(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", user.getId());
        claims.put("email", user.getEmail());
        claims.put("nick", user.getNickname());
        claims.put("role", user.getRole().name());
        claims.put("points", user.getPoints());
        Date now = new Date();
        Date exp = new Date(now.getTime() + expSeconds * 1000);
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parserBuilder().setSigningKey(getKey()).build().parseClaimsJws(token).getBody();
    }
}
