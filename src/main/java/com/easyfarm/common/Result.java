package com.easyfarm.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private int code;
    private String message;
    private T data;

    public static <T> Result<T> success() {
        return new Result<T>(200, "success", null);
    }

    public static <T> Result<T> success(String massage) {
        return new Result<T>(200, massage, null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<T>(200, "success", data);
    }

    public static <T> Result<T> success(String massage, T data) {
        return new Result<T>(200, massage, data);
    }

    public static <T> Result<T> fail() {
        return new Result<T>(201, "fail", null);
    }

    public static <T> Result<T> fail(T data) {
        return new Result<T>(201, "fail", data);
    }

    public static <T> Result<T> fail(int code, String massage) {
        return new Result<T>(code, massage,null);
    }

    public static <T> Result<T> fail(String massage, T data) {
        return new Result<T>(201, massage, data);
    }
}
