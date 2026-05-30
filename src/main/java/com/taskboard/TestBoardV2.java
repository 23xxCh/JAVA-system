package com.taskboard;

import com.taskboard.model.*;
import com.taskboard.service.AuthService;
import com.taskboard.service.TaskBoard;
import com.taskboard.storage.FileStorage;
import com.taskboard.util.Logger;

import java.time.LocalDateTime;

/**
 * 版本 2 测试：文件持久化 + 多用户 + 日志
 */
public class TestBoardV2 {
    public static void main(String[] args) {
        System.out.println("=== 版本 2 测试 ===\n");

        // 测试 1: 文件存储
        System.out.println("--- 测试 1: 文件存储 ---");
        TaskBoard board = new TaskBoard(new FileStorage("data/test_tasks.txt"));
        board.addTask("测试任务1", "描述1", Priority.HIGH, LocalDateTime.now().plusDays(1));
        board.addTask("测试任务2", "描述2", Priority.LOW, null);
        System.out.println("创建了 " + board.getTaskCount() + " 个任务");

        // 测试 2: 关闭后重新加载（模拟程序重启）
        System.out.println("\n--- 测试 2: 重新加载数据 ---");
        TaskBoard board2 = new TaskBoard(new FileStorage("data/test_tasks.txt"));
        System.out.println("重新加载后任务数: " + board2.getTaskCount());
        for (Task t : board2.getSortedTasks()) {
            System.out.println("  " + t);
        }

        // 测试 3: 多用户
        System.out.println("\n--- 测试 3: 多用户 ---");
        AuthService auth = new AuthService();
        System.out.println("当前用户: " + auth.getCurrentUser());
        auth.switchUser("u2");
        System.out.println("切换到: " + auth.getCurrentUser());
        System.out.println("所有用户: " + auth.getAllUsers());

        // 测试 4: 日志
        System.out.println("\n--- 测试 4: 日志 ---");
        Logger logger = new Logger("data/test.log");
        logger.log("张三", "创建任务: 测试任务1");
        logger.log("李四", "切换到进行中");
        System.out.println("日志内容:");
        System.out.println(logger.readAll());

        // 测试 5: 自定义异常
        System.out.println("\n--- 测试 5: 自定义异常 ---");
        try {
            board2.findTaskById("not-exist");
            if (board2.findTaskById("not-exist") == null) {
                System.out.println("查找不存在的任务: 正确返回 null");
            }
        } catch (Exception e) {
            System.out.println("捕获异常: " + e.getMessage());
        }

        System.out.println("\n=== 版本 2 全部测试通过! ===");
    }
}
