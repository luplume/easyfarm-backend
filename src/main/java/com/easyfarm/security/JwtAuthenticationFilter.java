package com.easyfarm.security;

import com.easyfarm.entity.LoginUser;
import com.easyfarm.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final TokenService tokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        SecurityContextHolder.clearContext();

        String token = extractToken(request);
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            if (tokenService.validate(token)) {
                setAuthentication(token, request);
            }
        } catch (Exception e) {
            log.warn("Token验证失败: uri={}, error={}", request.getRequestURI(), e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(SecurityConstants.TOKEN_HEADER);
        if (bearerToken == null || bearerToken.isEmpty()) {
            return null;
        }
        if (bearerToken.startsWith(SecurityConstants.TOKEN_PREFIX + " ")) {
            return bearerToken.substring((SecurityConstants.TOKEN_PREFIX + " ").length()).trim();
        }
        return bearerToken.trim();
    }

    private void setAuthentication(String token, HttpServletRequest request) {
        Claims claims = jwtUtils.parseToken(token);
        String username = claims.getSubject();
        Integer userId = claims.get("userId", Integer.class);

        if (username != null && userId != null) {
            LoginUser loginUser = new LoginUser(userId, username, token, new ArrayList<>());

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    loginUser, null, loginUser.getAuthorities()
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.debug("用户认证成功: userId={}, username={}", userId, username);
        }
    }
}
