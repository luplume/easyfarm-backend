package com.easyfarm.websocket;

import com.easyfarm.security.TokenService;
import com.easyfarm.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtils jwtUtils;
    private final TokenService tokenService;

    public static final String ATTR_USER_ID = "userId";
    public static final String ATTR_USERNAME = "username";

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        try {
            String token = extractToken(request);

            if (token == null || token.isEmpty()) {
                log.warn("WebSocket握手失败: 缺少token参数");
                return false;
            }

            if (!tokenService.validate(token)) {
                log.warn("WebSocket握手失败: token无效或已过期");
                return false;
            }

            Claims claims = jwtUtils.parseToken(token);
            Integer userId = claims.get("userId", Integer.class);
            String username = claims.getSubject();

            if (userId == null) {
                log.warn("WebSocket握手失败: token中缺少userId");
                return false;
            }

            attributes.put(ATTR_USER_ID, userId);
            attributes.put(ATTR_USERNAME, username);

            log.info("WebSocket握手成功: userId={}, username={}", userId, username);
            return true;
        } catch (Exception e) {
            log.error("WebSocket握手异常: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }

    private String extractToken(ServerHttpRequest request) {
        URI uri = request.getURI();
        List<String> tokenParams = UriComponentsBuilder.fromUri(uri).build().getQueryParams().get("token");

        if (tokenParams != null && !tokenParams.isEmpty()) {
            String token = tokenParams.get(0);
            if (token != null && !token.isEmpty()) {
                return jwtUtils.extractTokenFromBearer(token);
            }
        }
        return null;
    }
}
