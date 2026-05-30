package com.taskboard.service;

import com.taskboard.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户切换服务 — 管理当前登录用户。
 *
 * Java 知识点：
 * - 简单的状态管理：用字段记录当前用户
 * - 静态工厂方法：createUser() 不在构造器里创建，而是用静态方法
 * - Collections.unmodifiableList：返回不可修改的列表，防止外部篡改
 */
public class AuthService {

    private final List<User> users;
    private User currentUser;

    public AuthService() {
        this.users = new ArrayList<>();
        // 预置几个用户
        users.add(new User("u1", "张三"));
        users.add(new User("u2", "李四"));
        users.add(new User("u3", "王五"));
        this.currentUser = users.get(0); // 默认第一个用户
    }

    /**
     * 切换用户。
     */
    public void switchUser(String userId) {
        for (User user : users) {
            if (user.getId().equals(userId)) {
                this.currentUser = user;
                return;
            }
        }
        throw new RuntimeException("用户不存在: " + userId);
    }

    /**
     * 获取当前登录用户。
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * 获取所有用户（不可修改）。
     */
    public List<User> getAllUsers() {
        return List.copyOf(users); // Java 10+ 的不可修改副本
    }
}
