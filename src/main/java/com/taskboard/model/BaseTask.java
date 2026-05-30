package com.taskboard.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * 任务的抽象基类，实现了 Task 接口的通用逻辑。
 *
 * Java 知识点：
 * - abstract 类不能直接 new，必须被子类继承
 * - 字段用 private 保护，只通过 getter/setter 访问（封装）
 * - 实现 Comparable<BaseTask> 接口，定义排序规则
 * - UUID.randomUUID() 生成唯一 ID
 * - LocalDateTime.now() 获取当前时间
 */
public abstract class BaseTask implements Task, Comparable<BaseTask> {

    private final String id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private final LocalDateTime createdAt;

    protected BaseTask(String title, String description, Priority priority) {
        this.id = UUID.randomUUID().toString().substring(0, 8); // 取前 8 位，够用
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = Status.TODO; // 新任务默认待办
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 全参构造器 — 用于从文件/网络反序列化时重建对象。
     * 这是构造器重载：同一个类可以有多个构造器，参数列表不同。
     */
    protected BaseTask(String id, String title, String description, Priority priority,
                       Status status, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.createdAt = createdAt;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public Priority getPriority() {
        return priority;
    }

    @Override
    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    @Override
    public Status getStatus() {
        return status;
    }

    @Override
    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Comparable 接口的排序规则：
     * 1. 先按优先级降序（HIGH > MEDIUM > LOW）
     * 2. 优先级相同时，按创建时间升序（早创建的排前面）
     */
    @Override
    public int compareTo(BaseTask other) {
        int priorityCompare = this.priority.compareTo(other.priority);
        if (priorityCompare != 0) {
            return priorityCompare;
        }
        return this.createdAt.compareTo(other.createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseTask baseTask = (BaseTask) o;
        return Objects.equals(id, baseTask.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | 优先级:%s | 状态:%s | 创建:%s",
                id, title, priority, status, createdAt.format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm")));
    }
}
