package com.easyfarm.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 响应结果类
 * <p>
 * 统一API响应格式，包含状态码、消息、数据和时间戳
 * <p>
 * 泛型T表示响应数据的类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    /**
     * 状态码
     * <p>
     * 200: 成功
     * 201: 失败
     * 其他: 自定义错误码
     */
    private int code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 响应时间戳
     */
    private LocalDateTime timestamp;

    /**
     * 构造方法，自动设置时间戳
     */
    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * 成功响应，默认消息
     */
    public static <T> Result<T> success() {
        return new Result<T>(200, "操作成功", null);
    }

    /**
     * 成功响应，自定义消息
     */
    public static <T> Result<T> success(String message) {
        return new Result<T>(200, message, null);
    }

    /**
     * 成功响应，带数据
     */
    public static <T> Result<T> success(T data) {
        return new Result<T>(200, "操作成功", data);
    }

    /**
     * 成功响应，自定义消息和数据
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<T>(200, message, data);
    }

    /**
     * 失败响应，默认消息
     */
    public static <T> Result<T> fail() {
        return new Result<T>(201, "操作失败", null);
    }

    /**
     * 失败响应，带数据
     */
    public static <T> Result<T> fail(T data) {
        return new Result<T>(201, "操作失败", data);
    }

    /**
     * 失败响应，自定义错误码和消息
     */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<T>(code, message, null);
    }

    /**
     * 失败响应，自定义消息和数据
     */
    public static <T> Result<T> fail(String message, T data) {
        return new Result<T>(201, message, data);
    }
}
