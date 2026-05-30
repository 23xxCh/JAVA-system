package com.taskboard.exception;

import com.taskboard.dto.ApiResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器 — 统一处理所有未捕获的异常。
 *
 * Java 知识点：
 * - @RestControllerAdvice：组合注解 = @ControllerAdvice + @ResponseBody
 * - @ExceptionHandler：指定处理哪种异常
 * - 好处：不需要每个 Controller 都 try-catch，统一在这里处理
 * - 前端收到的永远是统一格式的 JSON 响应
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常（RuntimeException）。
     */
    @ExceptionHandler(RuntimeException.class)
    public ApiResponse<Void> handleRuntimeException(RuntimeException e) {
        return ApiResponse.error(400, e.getMessage());
    }

    /**
     * 处理所有其他未预期的异常。
     */
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
        return ApiResponse.error(500, "服务器内部错误: " + e.getMessage());
    }
}
