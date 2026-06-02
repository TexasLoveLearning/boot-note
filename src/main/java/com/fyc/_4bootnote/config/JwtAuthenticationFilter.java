package com.fyc._4bootnote.config;

import com.fyc._4bootnote.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器 —— 安检门 🚪
 *
 * 每个请求进来先过这里：
 *   ① 登录/注册？ → 放行
 *   ② 有 token？   → 验签 → 把 userId 塞进请求 → 放行
 *   ③ 没 token？   → 返回 401
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // ==================== ① 放行白名单 ====================
        String path = request.getRequestURI();
        if (path.contains("/api/user/login") || path.contains("/api/user/register")) {
            filterChain.doFilter(request, response);
            return;
        }

        // ==================== ② 检查 Authorization 头 ====================
        String authHeader = request.getHeader("Authorization");

        // 没有 token → 返回 401
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录，请先登录\"}");
            return;
        }

        // 提取真正的 token（去掉 "Bearer " 前缀）
        String token = authHeader.substring(7);

        // ==================== ③ 校验 Token ====================
        if (!jwtUtil.validateToken(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"Token无效或已过期，请重新登录\"}");
            return;
        }

        // ==================== ④ 放行前注入用户信息 ====================
        Long userId = jwtUtil.getUserIdFromToken(token);
        request.setAttribute("userId", userId);

        filterChain.doFilter(request, response);
    }
}
