package com.lyx.coalaccident.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lyx.coalaccident.common.Result;
import com.lyx.coalaccident.security.RequireRole;
import com.lyx.coalaccident.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String REQ_ATTR_CLAIMS = "jwtClaims";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 放行登录/注册
        String uri = request.getRequestURI();
        if ("/api/users/login".equals(uri) || "/api/users/register".equals(uri)) {
            return true;
        }

        String auth = request.getHeader("Authorization");
        if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) {
            writeUnauthorized(response, "未登录或缺少Token");
            return false;
        }

        String token = auth.substring("Bearer ".length()).trim();
        Claims claims;
        try {
            if (jwtUtil.isTokenExpired(token)) {
                writeUnauthorized(response, "登录已过期");
                return false;
            }
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            writeUnauthorized(response, "Token无效");
            return false;
        }

        request.setAttribute(REQ_ATTR_CLAIMS, claims);

        // 角色校验（若打了注解）
        if (handler instanceof HandlerMethod hm) {
            RequireRole requireRole = hm.getMethodAnnotation(RequireRole.class);
            if (requireRole == null) {
                requireRole = hm.getBeanType().getAnnotation(RequireRole.class);
            }
            if (requireRole != null) {
                Object roleObj = claims.get("role");
                String role = roleObj == null ? null : String.valueOf(roleObj);
                boolean ok = role != null && Arrays.stream(requireRole.value()).anyMatch(r -> r.equalsIgnoreCase(role));
                if (!ok) {
                    writeForbidden(response, "权限不足");
                    return false;
                }
            }
        }

        return true;
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, message)));
    }

    private void writeForbidden(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(403, message)));
    }
}

