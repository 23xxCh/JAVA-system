package com.taskboard.storage;

import com.taskboard.model.*;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件存储实现 — 把任务保存到文本文件，程序重启后数据不丢失。
 *
 * Java 知识点：
 * - BufferedReader / BufferedWriter：高效的文本文件读写
 * - try-with-resources：自动关闭流，不需要手动 close()
 * - File.exists() / File.createNewFile()：文件操作
 * - 字符串分割和拼接：简单的序列化/反序列化
 *
 * 文件格式（每行一个任务，字段用 | 分隔）：
 * id|title|description|priority|status|createdAt|deadline
 */
public class FileStorage implements TaskStorage {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String DELIMITER = "\\|"; // 正则中的 | 需要转义

    private final String filePath;

    public FileStorage(String filePath) {
        this.filePath = filePath;
        File file = new File(filePath);
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            throw new RuntimeException("无法创建数据文件: " + filePath, e);
        }
    }

    /**
     * 保存任务到文件。
     * try-with-resources：圆括号里的资源在 try 块结束时自动 close()。
     */
    @Override
    public void save(List<Task> tasks) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Task task : tasks) {
                writer.write(serializeTask(task));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("保存任务失败", e);
        }
    }

    @Override
    public List<Task> load() {
        List<Task> tasks = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    tasks.add(deserializeTask(line));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("读取任务失败", e);
        }
        return tasks;
    }

    /**
     * 序列化：Task 对象 → 一行文本
     */
    private String serializeTask(Task task) {
        String deadline = "";
        if (task instanceof DeadlinedTask) {
            LocalDateTime dl = ((DeadlinedTask) task).getDeadline();
            deadline = dl != null ? dl.format(FMT) : "";
        }

        return String.join("|",
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority().name(),
                task.getStatus().name(),
                task.getCreatedAt().format(FMT),
                deadline
        );
    }

    /**
     * 反序列化：一行文本 → Task 对象
     * 使用全参构造器重建对象。
     */
    private Task deserializeTask(String line) {
        String[] parts = line.split(DELIMITER);
        if (parts.length < 6) {
            throw new RuntimeException("数据格式错误: " + line);
        }

        String id = parts[0];
        String title = parts[1];
        String description = parts[2];
        Priority priority = Priority.valueOf(parts[3]);
        Status status = Status.valueOf(parts[4]);
        LocalDateTime createdAt = LocalDateTime.parse(parts[5], FMT);

        LocalDateTime deadline = null;
        if (parts.length > 6 && !parts[6].isEmpty()) {
            deadline = LocalDateTime.parse(parts[6], FMT);
        }

        // 用全参构造器重建 DeadlinedTask
        return new DeadlinedTask(id, title, description, priority, status, createdAt, deadline);
    }
}
