package org.example.backend.controller;

import io.jsonwebtoken.Claims;
import org.example.backend.entity.User;
import org.example.backend.repository.UserRepository;
import org.example.backend.util.JwtUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final JwtUtil jwt;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository users, JwtUtil jwt) {
        this.users = users;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email = Optional.ofNullable(body.get("email")).orElse("").trim().toLowerCase();
        String password = Optional.ofNullable(body.get("password")).orElse("");
        String nickname = Optional.ofNullable(body.get("nickname")).orElse("");
        if (email.isEmpty() || password.length() < 8) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "参数不合法"));
        }
        if (users.findByEmail(email).isPresent()) {
            return ResponseEntity.status(409).body(Collections.singletonMap("error", "邮箱已存在"));
        }
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(password));
        u.setNickname(nickname);
        u.setRole(User.Role.USER);
        u.setStatus(User.Status.ACTIVE);
        u.setPoints(100);
        users.save(u);
        String token = jwt.generate(u);
        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();
        Map<String, Object> res = new HashMap<>();
        res.put("id", u.getId());
        res.put("email", u.getEmail());
        res.put("nickname", u.getNickname());
        res.put("role", u.getRole().name());
        res.put("points", u.getPoints());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = Optional.ofNullable(body.get("email")).orElse("").trim().toLowerCase();
        String password = Optional.ofNullable(body.get("password")).orElse("");
        Optional<User> opt = users.findByEmail(email);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "邮箱或密码错误"));
        }
        User u = opt.get();
        if (u.getStatus() != User.Status.ACTIVE) {
            return ResponseEntity.status(403).body(Collections.singletonMap("error", "账号不可用"));
        }
        if (!encoder.matches(password, u.getPasswordHash())) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "邮箱或密码错误"));
        }
        String token = jwt.generate(u);
        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();
        Map<String, Object> res = new HashMap<>();
        res.put("id", u.getId());
        res.put("email", u.getEmail());
        res.put("nickname", u.getNickname());
        res.put("role", u.getRole().name());
        res.put("points", u.getPoints());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(res);
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@CookieValue(name = "token", required = false) String token) {
        if (token == null || token.isEmpty()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        try {
            Claims claims = jwt.parse(token);
            Long uid = ((Number) claims.get("uid")).longValue();
            Optional<User> opt = users.findById(uid);
            if (!opt.isPresent()) {
                return ResponseEntity.status(401).body(Collections.singletonMap("error", "用户不存在"));
            }
            User u = opt.get();
            Map<String, Object> res = new HashMap<>();
            res.put("id", u.getId());
            res.put("email", u.getEmail());
            res.put("nickname", u.getNickname());
            res.put("role", u.getRole().name());
            res.put("points", u.getPoints());
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "令牌无效"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(Collections.singletonMap("ok", true));
    }
}
