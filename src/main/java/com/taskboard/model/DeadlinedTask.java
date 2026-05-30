package com.taskboard.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 带截止日期的任务，继承 BaseTask。
 *
 * Java 知识点：
 * - extends 关键字实现继承：DeadlinedTask 拥有 BaseTask 的所有字段和方法
 * - @Override 标记重写父类方法（不加也能运行，但加了让编译器帮你检查）
 * - super() 调用父类构造器
 * - 多态：Task 类型的变量可以指向 DeadlinedTask 对象
 */
public class DeadlinedTask extends BaseTask {

    private LocalDateTime deadline;

    public DeadlinedTask(String title, String description, Priority priority, LocalDateTime deadline) {
        super(title, description, priority); // 调用父类构造器
        this.deadline = deadline;
    }

    /**
     * 全参构造器 — 用于从文件反序列化。
     * super(...) 必须是构造器的第一行。
     */
    public DeadlinedTask(String id, String title, String description, Priority priority,
                         Status status, LocalDateTime createdAt, LocalDateTime deadline) {
        super(id, title, description, priority, status, createdAt);
        this.deadline = deadline;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    /**
     * 重写 compareTo：优先级相同时，按截止日期排序（早截止的排前面）。
     * 如果没有截止日期（理论上不会），回退到按创建时间排。
     */
    @Override
    public int compareTo(BaseTask other) {
        int priorityCompare = getPriority().compareTo(other.getPriority());
        if (priorityCompare != 0) {
            return priorityCompare;
        }

        // 如果另一个也是 DeadlinedTask，按 deadline 排序
        if (other instanceof DeadlinedTask) {
            LocalDateTime otherDeadline = ((DeadlinedTask) other).deadline;
            if (this.deadline != null && otherDeadline != null) {
                return this.deadline.compareTo(otherDeadline);
            }
        }

        // 否则按创建时间排序
        return getCreatedAt().compareTo(other.getCreatedAt());
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd HH:mm");
        String deadlineStr = deadline != null ? deadline.format(fmt) : "无";
        return String.format("[%s] %s | 优先级:%s | 状态:%s | 截止:%s | 创建:%s",
                getId(), getTitle(), getPriority(), getStatus(),
                deadlineStr, getCreatedAt().format(fmt));
    }
}
