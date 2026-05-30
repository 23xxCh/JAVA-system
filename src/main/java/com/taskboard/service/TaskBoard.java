package com.taskboard.service;

import com.taskboard.model.*;
import com.taskboard.storage.TaskStorage;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 看板核心业务类 — 管理任务的增删改查。
 *
 * Java 知识点：
 * - 构造器注入：通过构造器接收 TaskStorage（依赖注入的基础形式）
 * - Lambda 表达式：(task) -> task.getStatus() == status 简写为 task -> task.getStatus() == status
 * - Stream API：filter（筛选）、sorted（排序）、collect（收集结果）
 * - Comparator.comparing()：链式定义排序规则
 * - Collectors.toList()：把 Stream 收集成 List
 */
public class TaskBoard {

    private final List<Task> tasks;
    private final TaskStorage storage;

    /**
     * 构造器注入 TaskStorage。
     * TaskBoard 不关心存储具体怎么实现，只调用接口方法。
     */
    public TaskBoard(TaskStorage storage) {
        this.storage = storage;
        this.tasks = storage.load(); // 启动时从存储加载数据
    }

    /**
     * 添加任务 — 总是创建 DeadlinedTask（带截止日期）。
     */
    public Task addTask(String title, String description, Priority priority, LocalDateTime deadline) {
        DeadlinedTask task = new DeadlinedTask(title, description, priority, deadline);
        tasks.add(task);
        save();
        return task;
    }

    /**
     * 删除任务。
     * Lambda + removeIf：一行代码删除所有匹配的任务。
     * removeIf 是 Java 8 的 List 新方法，接收一个 Predicate（判断条件）。
     */
    public boolean removeTask(String taskId) {
        boolean removed = tasks.removeIf(task -> task.getId().equals(taskId));
        if (removed) {
            save();
        }
        return removed;
    }

    /**
     * 更新任务的基本信息（标题和优先级）。
     * 先用 findTaskById 找到任务，再修改。
     */
    public Task updateTask(String taskId, String newTitle, Priority newPriority) {
        Task task = findTaskById(taskId);
        if (task != null) {
            task.setTitle(newTitle);
            task.setPriority(newPriority);
            save();
        }
        return task;
    }

    /**
     * 移动任务到新状态（待办 → 进行中 → 已完成）。
     */
    public Task moveTask(String taskId, Status newStatus) {
        Task task = findTaskById(taskId);
        if (task != null) {
            task.setStatus(newStatus);
            save();
        }
        return task;
    }

    /**
     * 获取所有任务。
     */
    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(tasks); // 返回不可修改的视图，防止外部篡改
    }

    /**
     * 按状态筛选任务。
     *
     * 这里用到了 Stream API 的核心操作链：
     * 1. tasks.stream()     → 把 List 转成 Stream（流式处理）
     * 2. .filter(...)       → 筛选：只保留条件为 true 的元素
     * 3. .sorted(...)       → 排序：按规则排列
     * 4. .collect(...)      → 收集：把 Stream 变回 List
     */
    public List<Task> getTasksByStatus(Status status) {
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * 获取排序后的所有任务。
     *
     * Comparator.comparing() 链式排序：
     * 1. 先按优先级降序（Priority 本身实现了 Comparable）
     * 2. 再按创建时间升序
     */
    public List<Task> getSortedTasks() {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::getPriority)
                        .thenComparing(Task::getCreatedAt))
                .collect(Collectors.toList());
    }

    /**
     * 按 ID 查找任务。
     * Stream 的 findFirst() 返回 Optional，isPresent() 检查是否找到。
     */
    public Task findTaskById(String taskId) {
        return tasks.stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst()
                .orElse(null); // 没找到返回 null
    }

    /**
     * 获取任务总数。
     */
    public int getTaskCount() {
        return tasks.size();
    }

    /**
     * 把当前数据保存到存储。
     */
    private void save() {
        storage.save(tasks);
    }
}
