package com.taskboard.util;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 简单文件日志 — 记录所有操作到日志文件。
 *
 * Java 知识点：
 * - FileWriter(file, true)：第二个参数 true 表示"追加模式"，不覆盖已有内容
 * - SimpleDateFormat / DateTimeFormatter：日期格式化
 * - synchronized：多线程安全（版本 3 会用到，这里先预习）
 * - try-with-resources 自动关闭流
 */
public class Logger {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String logFilePath;

    public Logger(String logFilePath) {
        this.logFilePath = logFilePath;
        // 确保日志文件存在
        File file = new File(logFilePath);
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            throw new RuntimeException("无法创建日志文件", e);
        }
    }

    /**
     * 记录一条日志。
     * synchronized 保证多线程环境下日志不会交错混乱。
     */
    public synchronized void log(String user, String action) {
        String timestamp = LocalDateTime.now().format(FMT);
        String logLine = String.format("[%s] [%s] %s", timestamp, user, action);

        // 追加写入日志文件
        try (FileWriter writer = new FileWriter(logFilePath, true);
             BufferedWriter bw = new BufferedWriter(writer)) {
            bw.write(logLine);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("写日志失败: " + e.getMessage());
        }
    }

    /**
     * 读取所有日志（用于查看操作历史）。
     */
    public String readAll() {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(logFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            return "读取日志失败";
        }
        return sb.toString();
    }
}
