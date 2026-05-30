package com.taskboard.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskboard.entity.UserEntity;
import com.taskboard.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务 — 处理注册、登录逻辑。
 *
 * Java 知识点：
 * - @Autowired：Spring 自动注入依赖（构造器注入更好，这里用字段注入简化）
 * - LambdaQueryWrapper：MyBatis-Plus 的条件构造器，用 Lambda 写查询条件
 * - PasswordEncoder：Spring Security 提供的密码加密接口
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 用户注册。
     */
    public UserEntity register(String username, String password, String nickname) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getUsername, username);
        if (userMapper.selectOne(wrapper) != null) {
            throw new RuntimeException("用户名已存在");
        }

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); // 加密密码
        user.setNickname(nickname);
        user.setCreatedAt(java.time.LocalDateTime.now());

        userMapper.insert(user);
        return user;
    }

    /**
     * 用户登录验证。
     */
    public UserEntity login(String username, String password) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getUsername, username);
        UserEntity user = userMapper.selectOne(wrapper);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        return user;
    }

    /**
     * 根据 ID 查找用户。
     */
    public UserEntity findById(Long id) {
        return userMapper.selectById(id);
    }
}
