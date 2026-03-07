package com.easyfarm.config;

import com.easyfarm.entity.LoginUser;
import com.easyfarm.service.impl.AuthServiceImpl;
import com.easyfarm.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

/**
 * JWT认证过滤器
 * 用于验证token并设置认证信息
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * 日志记录器
     */
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthServiceImpl authService;

    /**
     * Header名称
     */
    @Value("${spring.jwt.header.name}")
    private String headerName;

    /**
     * Header前缀
     */
    @Value("${spring.jwt.header.prefix}")
    private String headerPrefix;

    /**
     * 从请求头中获取token
     * @param request HttpServletRequest
     * @return token字符串
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(headerName);
        if (bearerToken == null || bearerToken.isEmpty()) {
            return null;
        }
        if (bearerToken.startsWith(headerPrefix + " ")) {
            return bearerToken.substring((headerPrefix + " ").length()).trim();
        }
        return bearerToken.trim();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            // 获取token
            String token = getTokenFromRequest(request);

            // 验证token
            if (token != null && validateToken(token)) {
                // 解析token
                Claims claims = jwtUtils.parseToken(token);
                String username = claims.getSubject();
                Integer userId = (Integer) claims.get("userId");

                // 创建LoginUser
                LoginUser loginUser = new LoginUser(userId, username, token, new ArrayList<>());

                // 创建认证token
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        loginUser, null, loginUser.getAuthorities()
                );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 设置认证信息
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            // 认证失败，清除认证信息
            SecurityContextHolder.clearContext();
            // 记录错误日志
            logger.error("JWT认证失败: {}", e.getMessage());
        }

        // 继续执行过滤器链
        filterChain.doFilter(request, response);
    }

    /**
     * 验证token是否有效
     * @param token token字符串
     * @return 是否有效
     */
    private boolean validateToken(String token) {
        // 检查token是否在黑名单中
        if (authService.isTokenInBlacklist(token)) {
            logger.warn("Token在黑名单中: {}", token);
            return false;
        }
        // 验证token是否过期
        return jwtUtils.validateToken(token);
    }
}
