package com.taskboard.model;

/**
 * 简单用户类 — 版本 2 用，无需密码。
 *
 * Java 知识点：
 * - POJO（Plain Old Java Object）：只有字段、getter/setter 的简单类
 * - 这是后续版本 UserEntity 的前身
 */
public class User {

    private final String id;
    private final String name;

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
