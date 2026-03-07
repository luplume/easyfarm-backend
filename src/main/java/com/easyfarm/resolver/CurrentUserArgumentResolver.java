package com.easyfarm.resolver;

import com.easyfarm.annotation.CurrentUser;
import com.easyfarm.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * 自定义参数解析器，用于处理@CurrentUser注解
 * 从token中解析用户信息并注入到控制器方法参数中
 */
@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, 
                                 NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        
        CurrentUser annotation = parameter.getParameterAnnotation(CurrentUser.class);
        
        // 从请求头中获取Authorization
        String authorization = webRequest.getHeader("Authorization");
        
        if (authorization == null || authorization.isEmpty()) {
            if (annotation.required()) {
                throw new IllegalArgumentException("Authorization header is required");
            }
            return null;
        }
        
        // 提取token
        String token = jwtUtils.extractTokenFromBearer(authorization);
        
        if (token == null || token.isEmpty()) {
            if (annotation.required()) {
                throw new IllegalArgumentException("Invalid Authorization header format");
            }
            return null;
        }
        
        // 解析token获取claims
        Claims claims = jwtUtils.parseToken(token);
        
        // 根据参数类型返回不同的用户信息
        Class<?> parameterType = parameter.getParameterType();
        if (parameterType == Integer.class || parameterType == int.class) {
            return claims.get("userId");
        } else if (parameterType == String.class) {
            return claims.get("username");
        } else if (parameterType == Claims.class) {
            return claims;
        }
        
        // 默认返回claims
        return claims;
    }
}
