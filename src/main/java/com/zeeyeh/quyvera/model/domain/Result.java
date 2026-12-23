package com.zeeyeh.quyvera.model.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 响应结构体
 * @author Qinloren
 * @date 2026/12/21 23:40
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 响应码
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
     * 响应时间
     */
    private long timestamp;

    /**
     * 构建成功响应结果
     * @return 成功响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> success() {
        return any(0, "successfully", null);
    }

    /**
     * 构建成功响应结果
     * @param message 响应消息
     * @return 成功响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> success(String message) {
        return any(0, message, null);
    }

    /**
     * 构建成功响应结果
     * @param data 响应数据
     * @return 成功响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> success(T data) {
        return any(0, "successfully", data);
    }

    /**
     * 构建成功响应结果
     * @param message 响应消息
     * @param data 响应数据
     * @return 成功响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> success(String message, T data) {
        return any(0, message, data);
    }

    /**
     * 构建失败响应结果
     * @return 失败响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> error() {
        return any(-1, "unsuccessfully", null);
    }

    /**
     * 构建失败响应结果
     * @param message 响应消息
     * @return 失败响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> error(String message) {
        return any(-1, message, null);
    }

    /**
     * 构建失败响应结果
     * @param data 响应数据
     * @return 失败响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> error(T data) {
        return any(-1, "unsuccessfully", data);
    }

    /**
     * 构建失败响应结果
     * @param message 响应消息
     * @param data 响应数据
     * @return 失败响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> error(String message, T data) {
        return any(-1, message, data);
    }

    /**
     * 构建自定义响应结果
     * @param code 状态码
     * @param message 响应消息
     * @param data 响应数据
     * @return 响应结果
     * @param <T> 数据类型
     */
    public static <T> Result<T> any(int code, String message, T data) {
        return new Result<>(code, message, data, System.currentTimeMillis());
    }

    /**
     * 校验响应结果是否成功
     * @param result 响应结果
     * @return 是否成功
     * @param <T> 数据类型
     */
    public static <T> Boolean isSuccess(Result<T> result) {
        if (result == null) {
            return false;
        }
        return 0 == result.getCode();
    }

    /**
     * 校验响应结果是否成功
     * @param result 响应结果
     * @return 是否成功
     * @param <T> 数据类型
     */
    public static <T> Boolean isError(Result<T> result) {
        if (result == null) {
            return false;
        }
        return 0 != result.getCode();
    }
}
