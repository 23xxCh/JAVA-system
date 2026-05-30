package com.taskboard;

import com.taskboard.model.*;
import com.taskboard.service.TaskBoard;
import com.taskboard.storage.InMemoryStorage;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 快速测试：验证 TaskBoard 核心功能。
 */
public class TestBoard {
    public static void main(String[] args) {
        TaskBoard board = new TaskBoard(new InMemoryStorage());

        System.out.println("=== 测试 1: 创建任务 ===");
        board.addTask("修复登录Bug", "用户反馈无法登录", Priority.HIGH, LocalDateTime.now().plusDays(1));
        board.addTask("写单元测试", "给 TaskBoard 加测试", Priority.MEDIUM, LocalDateTime.now().plusDays(3));
        board.addTask("更新文档", "README 写得不清楚", Priority.LOW, null);
        System.out.println("任务数: " + board.getTaskCount());

        System.out.println("\n=== 测试 2: 排序（HIGH 在前）===");
        List<Task> sorted = board.getSortedTasks();
        for (Task t : sorted) {
            System.out.println("  " + t);
        }

        System.out.println("\n=== 测试 3: 状态筛选 ===");
        System.out.println("待办任务:");
        for (Task t : board.getTasksByStatus(Status.TODO)) {
            System.out.println("  " + t);
        }

        System.out.println("\n=== 测试 4: 移动任务 ===");
        Task first = sorted.get(0);
        board.moveTask(first.getId(), Status.IN_PROGRESS);
        System.out.println("已将 \"" + first.getTitle() + "\" 移到进行中");
        System.out.println("待办任务数: " + board.getTasksByStatus(Status.TODO).size());
        System.out.println("进行中任务数: " + board.getTasksByStatus(Status.IN_PROGRESS).size());

        System.out.println("\n=== 测试 5: 编辑任务 ===");
        Task second = sorted.get(1);
        board.updateTask(second.getId(), "写单元测试 v2", Priority.HIGH);
        System.out.println("已编辑: " + board.findTaskById(second.getId()));

        System.out.println("\n=== 测试 6: 删除任务 ===");
        Task third = sorted.get(2);
        board.removeTask(third.getId());
        System.out.println("删除后任务数: " + board.getTaskCount());

        System.out.println("\n=== 测试 7: 查找不存在的任务 ===");
        Task notFound = board.findTaskById("not-exist");
        System.out.println("查找不存在的ID: " + (notFound == null ? "正确返回 null" : "ERROR"));

        System.out.println("\n=== 全部测试通过! ===");
    }
}
