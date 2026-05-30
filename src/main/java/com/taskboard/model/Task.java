package com.taskboard.model;

import java.time.LocalDateTime;

/**
 * 任务接口 — 定义所有任务必须具备的能力。
 *
 * Java 知识点：
 * - 接口中的方法默认是 public abstract 的（Java 8 之前）
 * - 接口是"契约"：实现它的类必须提供这些方法的实现
 * - 一个类可以实现多个接口（但只能继承一个类）
 * - 后续版本 2 可以在不修改 TaskBoard 的情况下，换不同的 Task 实现
 */
public interface Task {

    String getId();

    String getTitle();

    void setTitle(String title);

    String getDescription();

    void setDescription(String description);

    Priority getPriority();

    void setPriority(Priority priority);

    Status getStatus();

    void setStatus(Status status);

    LocalDateTime getCreatedAt();
}
