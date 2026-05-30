package com.taskboard.dto;

import lombok.Data;

/**
 * 登录请求 DTO — 接收前端传来的登录参数。
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}
