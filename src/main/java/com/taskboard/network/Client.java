package com.taskboard.network;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Socket 客户端 — 连接服务器，发送命令，接收推送。
 *
 * Java 知识点：
 * - Socket：连接服务器
 * - 两个线程：
 *   1. 主线程：读用户输入，发给服务器
 *   2. 接收线程：不停接收服务器推送的消息
 * - Thread + Runnable Lambda 简化写法
 * - volatile：标记变量"可能被其他线程修改"
 *
 * 用法: java Client [服务器地址] [端口号]
 */
public class Client {

    private static final String RESET = "\033[0m";
    private static final String GREEN = "\033[32m";
    private static final String YELLOW = "\033[33m";
    private static final String CYAN = "\033[36m";
    private static final String RED = "\033[31m";

    private final String host;
    private final int port;
    private Socket socket;
    private PrintWriter out;
    private volatile boolean running = true; // volatile：保证线程可见性

    private static final Pattern DATE_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}");

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println(CYAN + "已连接到服务器 " + host + ":" + port + RESET);

            // 启动接收线程：用 Lambda 创建 Runnable
            Thread receiverThread = new Thread(() -> {
                try {
                    String line;
                    while (running && (line = in.readLine()) != null) {
                        printServerMessage(line);
                    }
                } catch (IOException e) {
                    if (running) {
                        System.out.println(RED + "与服务器断开连接" + RESET);
                    }
                }
            });
            receiverThread.setDaemon(true);
            receiverThread.start();

            // 主线程：读取用户输入
            Scanner scanner = new Scanner(System.in);
            printHelp();

            while (running) {
                System.out.print("> ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) continue;

                handleInput(input);
            }

            scanner.close();
        } catch (IOException e) {
            System.err.println("连接服务器失败: " + e.getMessage());
        }
    }

    /**
     * 处理用户输入。
     */
    private void handleInput(String input) {
        String[] parts = input.split("\\s+", 2);
        String cmd = parts[0].toLowerCase();

        switch (cmd) {
            case "add":
                handleAdd(parts.length > 1 ? parts[1] : "");
                break;
            case "move":
                handleMove(parts.length > 1 ? parts[1] : "");
                break;
            case "remove":
                handleRemove(parts.length > 1 ? parts[1] : "");
                break;
            case "list":
                out.println("VIEW_ALL|client");
                break;
            case "status":
                handleViewByStatus(parts.length > 1 ? parts[1] : "");
                break;
            case "help":
                printHelp();
                break;
            case "quit":
            case "exit":
                running = false;
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println(CYAN + "已断开连接" + RESET);
                break;
            default:
                System.out.println(RED + "未知命令，输入 help 查看帮助" + RESET);
        }
    }

    private void handleAdd(String args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("标题: ");
        String title = sc.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println(RED + "标题不能为空" + RESET);
            return;
        }

        System.out.print("描述: ");
        String desc = sc.nextLine().trim();

        System.out.print("优先级 (1=高, 2=中, 3=低): ");
        String p = sc.nextLine().trim();
        String priority;
        switch (p) {
            case "1": priority = "HIGH"; break;
            case "2": priority = "MEDIUM"; break;
            case "3": priority = "LOW"; break;
            default: priority = "MEDIUM";
        }

        System.out.print("截止日期 (yyyy-MM-dd HH:mm, 回车跳过): ");
        String deadline = sc.nextLine().trim();

        out.println("ADD_TASK|client|" + title + "|" + desc + "|" + priority + "|" + deadline);
    }

    private void handleMove(String args) {
        String[] parts = args.split("\\s+");
        if (parts.length < 2) {
            System.out.println("用法: move <任务ID> <1=待办 2=进行中 3=已完成>");
            return;
        }

        String taskId = parts[0];
        String statusNum = parts[1];
        String status;
        switch (statusNum) {
            case "1": status = "TODO"; break;
            case "2": status = "IN_PROGRESS"; break;
            case "3": status = "DONE"; break;
            default:
                System.out.println(RED + "无效状态" + RESET);
                return;
        }

        out.println("MOVE_TASK|client|" + taskId + "|" + status);
    }

    private void handleRemove(String args) {
        if (args.isEmpty()) {
            System.out.println("用法: remove <任务ID>");
            return;
        }
        out.println("REMOVE_TASK|client|" + args.trim());
    }

    private void handleViewByStatus(String args) {
        String status;
        switch (args.trim()) {
            case "1": status = "TODO"; break;
            case "2": status = "IN_PROGRESS"; break;
            case "3": status = "DONE"; break;
            default:
                System.out.println("用法: status <1=待办 2=进行中 3=已完成>");
                return;
        }
        out.println("VIEW_STATUS|client|" + status);
    }

    /**
     * 打印服务器发来的消息。
     */
    private void printServerMessage(String line) {
        if (line.startsWith("TASK_LIST|")) {
            System.out.println(GREEN + line.substring(10) + RESET);
        } else if (line.startsWith("SYSTEM|")) {
            System.out.println(CYAN + "[系统] " + line.substring(7) + RESET);
        } else if (line.startsWith("TASK_ADDED|") || line.startsWith("TASK_MOVED|")
                || line.startsWith("TASK_REMOVED|")) {
            System.out.println(YELLOW + "[通知] " + line.split("\\|", 2)[1] + RESET);
        } else if (line.startsWith("ERROR|")) {
            System.out.println(RED + "[错误] " + line.substring(6) + RESET);
        } else {
            System.out.println(line);
        }
    }

    private void printHelp() {
        System.out.println(CYAN + "=== 命令帮助 ===");
        System.out.println("  add              - 创建任务");
        System.out.println("  list             - 查看所有任务");
        System.out.println("  status <1/2/3>   - 按状态查看 (1=待办 2=进行中 3=已完成)");
        System.out.println("  move <ID> <1/2/3> - 移动任务状态");
        System.out.println("  remove <ID>      - 删除任务");
        System.out.println("  help             - 显示帮助");
        System.out.println("  quit             - 断开连接" + RESET);
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 9999;
        new Client(host, port).start();
    }
}
