package com.echo.dotmart.common;

import lombok.Data;

import java.util.List;

/**
 * 统一接口响应封装类
 * @param <T> 数据类型
 * by shengjing19(Hisx12123)
 * 2026/2/15
 */
@Data
public class ApiResponse<T> {
    /*成功与否*/
    private boolean success;
    /*信息*/
    private String message;
    /*返回的对应数据*/
    private T data;


    private ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // 成功 - 无数据
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null);
    }

    // 成功 - 带数据
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Success", data);
    }

    // 成功 - 带消息和数据
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /**
     * 成功 - 专门用于返回列表
     * 作用：防止返回 null，如果 list 为 null 自动转为 []
     */
    public static <T> ApiResponse<List<T>> successList(List<T> data) {
        if (data == null) {
            data = java.util.Collections.emptyList();
        }
        return new ApiResponse<>(true, "Success", data);
    }

    /**
     * 成功 - 返回空列表但带有特定消息
     * 用法：return ApiResponse.successList("未指定类型");
     */
    public static <T> ApiResponse<List<T>> successList(String message) {
        return new ApiResponse<>(true, message, java.util.Collections.emptyList());
    }

    // 失败
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}