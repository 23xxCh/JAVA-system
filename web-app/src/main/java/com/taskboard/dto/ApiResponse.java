package com.taskboard.dto;

import lombok.Data;

/**
 * 统一响应格式 — 所有 API 返回统一的 JSON 结构。
 *
 * Java 知识点：
 * - 泛型 <T>：响应数据可以是任何类型
 * - @Data：Lombok 自动生成 getter/setter
 */
@Data
public class ApiResponse<T> {

    private int code;       // 状态码：200 成功，400 参数错误，401 未登录，500 服务器错误
    private String message; // 提示信息
    private T data;         // 响应数据

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage("success");
        response.setData(data);
        return response;
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }
}
