package com.workorder.dddcore.common.model;


import lombok.Data;
import cn.hutool.http.HttpStatus;

@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;
    private long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> Result<T> success(T data) {
        Result<T> response = new Result<>();
        response.setCode(HttpStatus.HTTP_OK);
        response.setMessage("success");
        response.setData(data);
        return response;
    }

    public static <T> Result<T> success(String message) {
        Result<T> response = new Result<>();
        response.setCode(HttpStatus.HTTP_OK);
        response.setMessage(message);
        return response;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> response = new Result<>();
        response.setCode(HttpStatus.HTTP_OK);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> response = new Result<>();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    public static <T> Result<T> error(String message) {
        return error(HttpStatus.HTTP_INTERNAL_ERROR, message);
    }
}