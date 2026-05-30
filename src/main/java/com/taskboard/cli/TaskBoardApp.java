package com.taskboard.cli;

import com.taskboard.model.*;
import com.taskboard.service.AuthService;
import com.taskboard.service.TaskBoard;
import com.taskboard.storage.FileStorage;
import com.taskboard.util.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * 命令行界面 v2 — 支持多用户切换 + 文件持久化 + 操作日志。
 *
 * 相比版本 1 的变化：
 * - 启动时先选择用户（简易登录）
 * - 数据保存到文件，重启不丢失
 * - 每次操作都记录日志
 * - 使用 try-with-resources 确保资源关闭
 * - 使用自定义异常处理错误
 */
public class TaskBoardApp {

    private static final String RESET = "\033[0m";
    private static final String RED = "\033[31m";
    private static final String GREEN = "\033[32m";
    private static final String YELLOW = "\033[33m";
    private static final String BLUE = "\033[34m";
    private static final String CYAN = "\033[36m";
    private static final String BOLD = "\033[1m";

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Pattern DATE_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}");

    private final TaskBoard board;
    private final AuthService auth;
    private final Logger logger;
    private final Scanner scanner;

    public TaskBoardApp() {
        // 版本 2：用 FileStorage 替代 InMemoryStorage，其他都不用改！
        this.board = new TaskBoard(new FileStorage("data/tasks.txt"));
        this.auth = new AuthService();
        this.logger = new Logger("data/operation.log");
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        printBanner();

        // 先登录
        if (!login()) {
            printColored("登录失败，退出程序。", RED);
            return;
        }

        // 主循环
        while (true) {
            printMenu();
            String choice = readInput("请选择: ");

            switch (choice) {
                case "1": createTask(); break;
                case "2": viewAllTasks(); break;
                case "3": viewTasksByStatus(); break;
                case "4": moveTask(); break;
                case "5": editTask(); break;
                case "6": deleteTask(); break;
                case "7": switchUser(); break;
                case "8": viewLog(); break;
                case "0":
                    printColored("再见！数据已保存到文件。", CYAN);
                    scanner.close();
                    return;
                default:
                    printColored("无效选择，请输入 0-8", RED);
            }
            System.out.println();
        }
    }

    /**
     * 简易登录：选择一个用户。
     */
    private boolean login() {
        printColored("=== 请选择用户 ===", GREEN);
        List<User> users = auth.getAllUsers();
        for (int i = 0; i < users.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + users.get(i).getName());
        }

        String input = readInput("输入编号: ");
        try {
            int index = Integer.parseInt(input) - 1;
            if (index < 0 || index >= users.size()) {
                printColored("无效编号！", RED);
                return false;
            }
            auth.switchUser(users.get(index).getId());
            logger.log(auth.getCurrentUser().getName(), "登录系统");
            printColored("欢迎, " + auth.getCurrentUser().getName() + "!", GREEN);
            return true;
        } catch (NumberFormatException e) {
            printColored("请输入数字！", RED);
            return false;
        }
    }

    /**
     * 切换用户。
     */
    private void switchUser() {
        printColored("=== 切换用户 ===", BLUE);
        List<User> users = auth.getAllUsers();
        for (int i = 0; i < users.size(); i++) {
            String marker = users.get(i).equals(auth.getCurrentUser()) ? " (当前)" : "";
            System.out.println("  " + (i + 1) + ". " + users.get(i).getName() + marker);
        }

        String input = readInput("选择新用户编号: ");
        try {
            int index = Integer.parseInt(input) - 1;
            if (index < 0 || index >= users.size()) {
                printColored("无效编号！", RED);
                return;
            }
            String oldName = auth.getCurrentUser().getName();
            auth.switchUser(users.get(index).getId());
            logger.log(oldName, "切换到用户: " + auth.getCurrentUser().getName());
            printColored("已切换到: " + auth.getCurrentUser().getName(), GREEN);
        } catch (NumberFormatException e) {
            printColored("请输入数字！", RED);
        }
    }

    /**
     * 查看操作日志。
     */
    private void viewLog() {
        printColored("=== 操作日志 ===", BLUE);
        String log = logger.readAll();
        if (log.trim().isEmpty()) {
            printColored("暂无日志", CYAN);
        } else {
            System.out.println(log);
        }
    }

    private void printMenu() {
        String user = auth.getCurrentUser().getName();
        System.out.println(BOLD + "╔══════════════════════════════╗");
        System.out.println("║  任务看板 v2.0  [" + user + "]");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. 创建任务                 ║");
        System.out.println("║  2. 查看所有任务             ║");
        System.out.println("║  3. 按状态查看               ║");
        System.out.println("║  4. 移动任务（改状态）       ║");
        System.out.println("║  5. 编辑任务                 ║");
        System.out.println("║  6. 删除任务                 ║");
        System.out.println("║  7. 切换用户                 ║");
        System.out.println("║  8. 查看日志                 ║");
        System.out.println("║  0. 退出                     ║");
        System.out.println("╚══════════════════════════════╝" + RESET);
    }

    private void createTask() {
        printColored("=== 创建新任务 ===", GREEN);

        String title = readInput("标题: ");
        if (title.trim().isEmpty()) {
            printColored("标题不能为空！", RED);
            return;
        }

        String description = readInput("描述: ");
        Priority priority = readPriority();
        LocalDateTime deadline = readDeadline();

        Task task = board.addTask(title, description, priority, deadline);
        logger.log(auth.getCurrentUser().getName(),
                "创建任务: " + title + " (ID:" + task.getId() + ")");
        printColored("任务创建成功！ID: " + task.getId(), GREEN);
    }

    private void viewAllTasks() {
        List<Task> tasks = board.getSortedTasks();
        printColored("=== 所有任务（按优先级排序）===", BLUE);
        printTaskList(tasks);
    }

    private void viewTasksByStatus() {
        Status status = readStatus();
        List<Task> tasks = board.getTasksByStatus(status);
        printColored("=== " + status.getLabel() + "的任务 ===", BLUE);
        printTaskList(tasks);
    }

    private void moveTask() {
        String taskId = readInput("输入任务 ID: ");
        Task task = board.findTaskById(taskId);
        if (task == null) {
            printColored("找不到该任务！", RED);
            return;
        }

        printColored("当前状态: " + task.getStatus(), YELLOW);
        Status newStatus = readStatus();
        board.moveTask(taskId, newStatus);
        logger.log(auth.getCurrentUser().getName(),
                "移动任务: " + task.getTitle() + " → " + newStatus.getLabel());
        printColored("任务已移动到: " + newStatus.getLabel(), GREEN);
    }

    private void editTask() {
        String taskId = readInput("输入任务 ID: ");
        Task task = board.findTaskById(taskId);
        if (task == null) {
            printColored("找不到该任务！", RED);
            return;
        }

        printColored("当前信息: " + task, YELLOW);
        String newTitle = readInput("新标题 (回车保持不变): ");
        if (newTitle.trim().isEmpty()) {
            newTitle = task.getTitle();
        }

        Priority newPriority = readPriority();
        board.updateTask(taskId, newTitle, newPriority);
        logger.log(auth.getCurrentUser().getName(),
                "编辑任务: " + newTitle + " (ID:" + taskId + ")");
        printColored("任务已更新！", GREEN);
    }

    private void deleteTask() {
        String taskId = readInput("输入任务 ID: ");
        Task task = board.findTaskById(taskId);
        if (task == null) {
            printColored("找不到该任务！", RED);
            return;
        }

        printColored("即将删除: " + task.getTitle(), YELLOW);
        String confirm = readInput("确认删除？(y/n): ");
        if ("y".equalsIgnoreCase(confirm)) {
            board.removeTask(taskId);
            logger.log(auth.getCurrentUser().getName(),
                    "删除任务: " + task.getTitle() + " (ID:" + taskId + ")");
            printColored("已删除！", GREEN);
        } else {
            printColored("取消删除", CYAN);
        }
    }

    // ==================== 辅助方法 ====================

    private void printTaskList(List<Task> tasks) {
        if (tasks.isEmpty()) {
            printColored("  （暂无任务）", CYAN);
            return;
        }
        for (Task task : tasks) {
            System.out.println("  " + colorByStatus(task.getStatus()) + task + RESET);
        }
        System.out.println("  共 " + tasks.size() + " 个任务");
    }

    private Priority readPriority() {
        while (true) {
            String input = readInput("优先级 (1=高, 2=中, 3=低): ");
            switch (input.trim()) {
                case "1": return Priority.HIGH;
                case "2": return Priority.MEDIUM;
                case "3": return Priority.LOW;
                default: printColored("请输入 1/2/3", RED);
            }
        }
    }

    private LocalDateTime readDeadline() {
        while (true) {
            String input = readInput("截止日期 (格式: 2026-06-01 18:00, 回车跳过): ");
            if (input.trim().isEmpty()) return null;

            if (!DATE_PATTERN.matcher(input.trim()).matches()) {
                printColored("格式错误！请用 yyyy-MM-dd HH:mm 格式", RED);
                continue;
            }

            try {
                return LocalDateTime.parse(input.trim(), DATE_FMT);
            } catch (DateTimeParseException e) {
                printColored("日期无效！例如：2026-06-01 18:00", RED);
            }
        }
    }

    private Status readStatus() {
        while (true) {
            String input = readInput("状态 (1=待办, 2=进行中, 3=已完成): ");
            switch (input.trim()) {
                case "1": return Status.TODO;
                case "2": return Status.IN_PROGRESS;
                case "3": return Status.DONE;
                default: printColored("请输入 1/2/3", RED);
            }
        }
    }

    private String readInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private void printColored(String text, String color) {
        System.out.println(color + text + RESET);
    }

    private String colorByStatus(Status status) {
        switch (status) {
            case TODO: return YELLOW;
            case IN_PROGRESS: return BLUE;
            case DONE: return GREEN;
            default: return RESET;
        }
    }

    private void printBanner() {
        System.out.println(CYAN + BOLD);
        System.out.println("  ╔══════════════════════════════════╗");
        System.out.println("  ║   任务看板 Task Board v2.0       ║");
        System.out.println("  ║   多用户 · 文件持久化            ║");
        System.out.println("  ╚══════════════════════════════════╝");
        System.out.println(RESET);
    }

    public static void main(String[] args) {
        new TaskBoardApp().run();
    }
}
