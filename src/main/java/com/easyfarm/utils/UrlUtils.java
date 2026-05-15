package com.easyfarm.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class UrlUtils {

    private static String baseUrl;

    @Value("${server.base-url:}")
    public void setBaseUrl(String baseUrl) {
        UrlUtils.baseUrl = baseUrl;
    }

    public static String getFullUrl(String relativePath) {
        if (!StringUtils.hasText(relativePath)) {
            return relativePath;
        }
        
        if (relativePath.startsWith("http://") || relativePath.startsWith("https://")) {
            return relativePath;
        }
        
        if (!StringUtils.hasText(baseUrl)) {
            return relativePath;
        }
        
        if (relativePath.startsWith("/")) {
            return baseUrl + relativePath;
        }
        
        return baseUrl + "/" + relativePath;
    }

    public static String getFullUrl(String relativePath, String defaultUrl) {
        if (!StringUtils.hasText(relativePath)) {
            return defaultUrl;
        }
        return getFullUrl(relativePath);
    }
    
    public static String getRelativeUrl(String fullUrl) {
        if (!StringUtils.hasText(fullUrl)) {
            return fullUrl;
        }
        
        if (!StringUtils.hasText(baseUrl)) {
            return fullUrl;
        }
        
        if (fullUrl.startsWith(baseUrl)) {
            String relativePath = fullUrl.substring(baseUrl.length());
            if (relativePath.isEmpty()) {
                return fullUrl;
            }
            if (!relativePath.startsWith("/")) {
                return "/" + relativePath;
            }
            return relativePath;
        }
        
        return fullUrl;
    }
}
