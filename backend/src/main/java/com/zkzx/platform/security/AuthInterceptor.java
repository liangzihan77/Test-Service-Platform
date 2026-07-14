package com.zkzx.platform.security;

import com.zkzx.platform.common.BusinessException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录");
        }
        Claims claims = jwtUtil.parse(header.substring(7));
        AuthUser user = new AuthUser(
                ((Number) claims.get("userId")).longValue(),
                claims.getSubject(),
                String.valueOf(claims.get("role"))
        );
        AuthContext.set(user);
        if (!"GET".equalsIgnoreCase(request.getMethod())
                && !request.getRequestURI().equals("/api/logout")
                && !user.isAdmin()) {
            throw new BusinessException(403, "无权限");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }
}
