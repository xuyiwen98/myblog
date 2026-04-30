package com.example.microblog.interceptor;

import com.example.microblog.dto.ApiResponse;
import com.example.microblog.entity.AuthToken;
import com.example.microblog.mapper.AuthTokenMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthTokenMapper authTokenMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuthInterceptor(AuthTokenMapper authTokenMapper) {
        this.authTokenMapper = authTokenMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        String uri = request.getRequestURI();
        boolean isApiRequest = uri.startsWith("/api/");

        // Allow public GET requests to post detail page
        if ("GET".equals(request.getMethod()) && uri.matches("/posts/\\d+")) {
            return true;
        }

        String token = extractToken(request);

        if (token != null) {
            AuthToken authToken = authTokenMapper.findByToken(token);
            if (authToken != null) {
                if (authToken.getLastUsedAt().plusDays(7).isBefore(LocalDateTime.now())) {
                    authTokenMapper.deleteById(authToken.getId());
                    if (isApiRequest) {
                        writeUnauthorized(response);
                    } else {
                        response.sendRedirect("/login");
                    }
                    return false;
                }
                authToken.setLastUsedAt(LocalDateTime.now());
                authTokenMapper.updateById(authToken);
                return true;
            }
        }

        if (isApiRequest) {
            writeUnauthorized(response);
        } else {
            response.sendRedirect("/login");
        }
        return false;
    }

    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setContentType("application/json;charset=utf-8");
        response.setStatus(401);
        ApiResponse<Void> body = ApiResponse.fail("未登录或登录已过期");
        response.getWriter().write(objectMapper.writeValueAsString(body));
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

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }

        return null;
    }
}
