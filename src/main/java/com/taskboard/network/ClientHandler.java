package com.taskboard.network;

import com.taskboard.model.*;
import com.taskboard.service.TaskBoard;
import com.taskboard.storage.FileStorage;

import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 处理单个客户端连接 — 每个客户端一个线程。
 *
 * Java 知识点：
 * - Thread + Runnable：每个连接是一个线程
 * - Socket IO：读取客户端命令，返回结果
 * - CopyOnWriteArrayList：线程安全的列表（写时复制）
 * - synchronized：保护共享数据
 */
public class ClientHandler implements Runnable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Socket socket;
    private final TaskBoard board;
    private final CopyOnWriteArrayList<ClientHandler> clients; // 所有连接的客户端
    private final String userId;

    // 每个客户端有一个输出流，用来向客户端发送消息
    private PrintWriter out;

    public ClientHandler(Socket socket, TaskBoard board,
                         CopyOnWriteArrayList<ClientHandler> clients, String userId) {
        this.socket = socket;
        this.board = board;
        this.clients = clients;
        this.userId = userId;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            out = new PrintWriter(socket.getOutputStream(), true);

            // 欢迎消息
            sendMessage("SYSTEM|欢迎连接任务看板服务器！用户: " + userId);

            // 把当前所有任务发给新连接的客户端
            sendAllTasks();

            String line;
            while ((line = in.readLine()) != null) {
                try {
                    Message msg = Message.deserialize(line);
                    handleMessage(msg);
                } catch (Exception e) {
                    sendMessage("ERROR|" + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("客户端断开: " + userId);
        } finally {
            clients.remove(this);
            broadcast("SYSTEM|" + userId + " 已断开连接");
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    /**
     * 处理客户端发来的消息。
     */
    private void handleMessage(Message msg) {
        switch (msg.getType()) {
            case "ADD_TASK":
                handleAddTask(msg);
                break;
            case "MOVE_TASK":
                handleMoveTask(msg);
                break;
            case "VIEW_ALL":
                sendAllTasks();
                break;
            case "VIEW_STATUS":
                handleViewByStatus(msg);
                break;
            case "REMOVE_TASK":
                handleRemoveTask(msg);
                break;
            default:
                sendMessage("ERROR|未知命令: " + msg.getType());
        }
    }

    /**
     * 处理添加任务。
     * 格式: ADD_TASK|user|title|description|priority
     */
    private void handleAddTask(Message msg) {
        String[] parts = msg.getData().split("\\|", 4);
        if (parts.length < 3) {
            sendMessage("ERROR|参数不足");
            return;
        }

        String title = parts[0];
        String description = parts[1];
        Priority priority = Priority.valueOf(parts[2]);
        LocalDateTime deadline = parts.length > 3 && !parts[3].isEmpty()
                ? LocalDateTime.parse(parts[3], FMT) : null;

        Task task = board.addTask(title, description, priority, deadline);
        broadcast("TASK_ADDED|" + msg.getUser() + " 创建了任务: " + title + " (ID:" + task.getId() + ")");
    }

    /**
     * 处理移动任务。
     * 格式: MOVE_TASK|user|taskId|newStatus
     */
    private void handleMoveTask(Message msg) {
        String[] parts = msg.getData().split("\\|");
        if (parts.length < 2) {
            sendMessage("ERROR|参数不足");
            return;
        }

        String taskId = parts[0];
        Status newStatus = Status.valueOf(parts[1]);
        Task task = board.moveTask(taskId, newStatus);

        if (task != null) {
            broadcast("TASK_MOVED|" + msg.getUser() + " 把 \"" + task.getTitle() + "\" 移到 " + newStatus.getLabel());
        } else {
            sendMessage("ERROR|任务不存在: " + taskId);
        }
    }

    /**
     * 处理删除任务。
     */
    private void handleRemoveTask(Message msg) {
        String[] parts = msg.getData().split("\\|");
        if (parts.length < 1) {
            sendMessage("ERROR|参数不足");
            return;
        }

        String taskId = parts[0];
        Task task = board.findTaskById(taskId);
        if (task != null) {
            board.removeTask(taskId);
            broadcast("TASK_REMOVED|" + msg.getUser() + " 删除了任务: " + task.getTitle());
        } else {
            sendMessage("ERROR|任务不存在: " + taskId);
        }
    }

    /**
     * 按状态查看。
     */
    private void handleViewByStatus(Message msg) {
        Status status = Status.valueOf(msg.getData());
        List<Task> tasks = board.getTasksByStatus(status);
        StringBuilder sb = new StringBuilder();
        for (Task t : tasks) {
            sb.append(t.toString()).append("\n");
        }
        sendMessage("TASK_LIST|" + status.getLabel() + "的任务:\n" + sb);
    }

    /**
     * 发送所有任务给当前客户端。
     */
    private void sendAllTasks() {
        List<Task> tasks = board.getSortedTasks();
        StringBuilder sb = new StringBuilder();
        for (Task t : tasks) {
            sb.append(t.toString()).append("\n");
        }
        if (sb.length() == 0) sb.append("暂无任务");
        sendMessage("TASK_LIST|" + sb.toString());
    }

    /**
     * 向当前客户端发送消息。
     */
    private void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    /**
     * 广播消息给所有客户端。
     * synchronized 保护 clients 列表的迭代安全。
     */
    private void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.sendMessage(message);
            }
        }
    }
}
