package com.easyfarm.security;

public final class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer";

    public static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";
    public static final String LOGIN_ATTEMPTS_PREFIX = "login:attempts:";
    public static final String USER_LOCKED_PREFIX = "user:locked:";

    public static final String UNAUTHORIZED_MESSAGE = "用户未登录或登录已过期";
    public static final String FORBIDDEN_MESSAGE = "无权限访问该资源";

    public static final String REFRESH_TOKEN_TYPE = "refresh";
}
