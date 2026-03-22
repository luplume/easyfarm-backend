package com.easyfarm.resolver;

import com.easyfarm.annotation.CurrentUser;
import com.easyfarm.security.TokenService;
import com.easyfarm.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
@RequiredArgsConstructor
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    private final JwtUtils jwtUtils;
    private final TokenService tokenService;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        CurrentUser annotation = parameter.getParameterAnnotation(CurrentUser.class);
        String authorization = webRequest.getHeader("Authorization");

        if (authorization == null || authorization.isEmpty()) {
            if (annotation.required()) {
                throw new IllegalArgumentException("Authorization header is required");
            }
            return null;
        }

        String token = tokenService.extractToken(authorization);
        if (token == null || token.isEmpty()) {
            if (annotation.required()) {
                throw new IllegalArgumentException("Invalid Authorization header format");
            }
            return null;
        }

        Claims claims = jwtUtils.parseToken(token);
        Class<?> parameterType = parameter.getParameterType();

        if (parameterType == Integer.class || parameterType == int.class) {
            return claims.get("userId");
        } else if (parameterType == String.class) {
            return claims.get("username");
        } else if (parameterType == Claims.class) {
            return claims;
        }

        return claims;
    }
}
