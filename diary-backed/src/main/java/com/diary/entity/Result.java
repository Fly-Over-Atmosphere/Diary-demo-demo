package com.diary.entity;

public class Result<T> {
    private Integer code; // 响应码 0-成功 1-失败
    private String message;   // 提示信息，和接口文档样例完全一致
    private T data;       // 响应数据

    public Result() {
    }

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    // 成功响应（带数据）
    public static <T> Result<T> success(T data) {
        return new Result<>(0, "操作成功", data);
    }

    // 成功响应（无数据）
    public static <T> Result<T> success() {
        return new Result<>(0, "操作成功", null);
    }

    // 失败响应
    public static <T> Result<T> error(String message) {
        return new Result<>(1, message, null);
    }
}