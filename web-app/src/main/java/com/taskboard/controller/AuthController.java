package com.taskboard.controller;

import com.taskboard.dto.ApiResponse;
import com.taskboard.dto.LoginRequest;
import com.taskboard.entity.UserEntity;
import com.taskboard.service.JwtService;
import com.taskboard.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 — 处理注册和登录。
 *
 * Java 知识点：
 * - @RestController：= @Controller + @ResponseBody，方法返回值直接转 JSON
 * - @RequestMapping：指定 URL 路径
 * - @PostMapping：处理 POST 请求
 * - @RequestBody：把请求体的 JSON 自动转成 Java 对象
 * - @CrossOrigin：允许跨域请求（前端在不同端口时需要）
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    /**
     * 注册 API：POST /api/auth/register
     */
    @PostMapping("/register")
    public ApiResponse<?> register(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            String nickname = request.getOrDefault("nickname", username);

            UserEntity user = userService.register(username, password, nickname);

            String token = jwtService.generateToken(user.getId(), user.getUsername());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", Map.of("id", user.getId(), "username", user.getUsername(),
                    "nickname", user.getNickname()));

            return ApiResponse.success(data);
        } catch (Exception e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /**
     * 登录 API：POST /api/auth/login
     */
    @PostMapping("/login")
    public ApiResponse<?> login(@RequestBody LoginRequest request) {
        try {
            UserEntity user = userService.login(request.getUsername(), request.getPassword());
            String token = jwtService.generateToken(user.getId(), user.getUsername());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", Map.of("id", user.getId(), "username", user.getUsername(),
                    "nickname", user.getNickname()));

            return ApiResponse.success(data);
        } catch (Exception e) {
            return ApiResponse.error(401, e.getMessage());
        }
    }
}
