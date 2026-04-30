package com.example.microblog.controller.api;

import com.example.microblog.config.BlogProperties;
import com.example.microblog.dto.ApiResponse;
import com.example.microblog.entity.AuthToken;
import com.example.microblog.mapper.AuthTokenMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final BlogProperties blogProperties;
    private final AuthTokenMapper authTokenMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    public AuthApiController(BlogProperties blogProperties, AuthTokenMapper authTokenMapper) {
        this.blogProperties = blogProperties;
        this.authTokenMapper = authTokenMapper;
    }

    @PostMapping("/login")
    public ApiResponse<Void> login(@RequestBody Map<String, String> body,
                                   HttpServletResponse response) {
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");

        if (!blogProperties.getUsername().equals(username)) {
            return ApiResponse.fail("用户名或密码错误");
        }
        if (!passwordEncoder.matches(password, blogProperties.getPassword())) {
            return ApiResponse.fail("用户名或密码错误");
        }

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);

        AuthToken authToken = new AuthToken();
        authToken.setToken(token);
        authToken.setCreatedAt(LocalDateTime.now());
        authToken.setLastUsedAt(LocalDateTime.now());
        authTokenMapper.insert(authToken);

        Cookie cookie = new Cookie("token", token);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(365 * 24 * 60 * 60);
        response.addCookie(cookie);

        return ApiResponse.ok(null);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        String token = extractToken(request);
        if (token != null) {
            AuthToken authToken = authTokenMapper.findByToken(token);
            if (authToken != null) {
                authTokenMapper.deleteById(authToken.getId());
            }
        }

        Cookie cookie = new Cookie("token", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ApiResponse.ok(null);
    }

    @GetMapping("/status")
    public ApiResponse<Boolean> status(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            return ApiResponse.ok(false);
        }
        AuthToken authToken = authTokenMapper.findByToken(token);
        if (authToken == null) {
            return ApiResponse.ok(false);
        }
        if (authToken.getLastUsedAt().plusDays(7).isBefore(LocalDateTime.now())) {
            authTokenMapper.deleteById(authToken.getId());
            return ApiResponse.ok(false);
        }
        return ApiResponse.ok(true);
    }

    private String extractToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
