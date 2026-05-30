package com.taskboard.network;

/**
 * 网络消息协议 — 客户端和服务端之间传递的消息格式。
 *
 * Java 知识点：
 * - 简单的 JSON 手动序列化（不依赖外部库）
 * - 消息类型：命令 + 数据
 */
public class Message {

    private String type;    // 消息类型：ADD_TASK, MOVE_TASK, VIEW_TASKS, etc.
    private String user;    // 发送者
    private String data;    // 数据（JSON 格式的字符串）

    public Message(String type, String user, String data) {
        this.type = type;
        this.user = user;
        this.data = data;
    }

    /**
     * 序列化：Message → 字符串
     * 格式：TYPE|USER|DATA
     */
    public String serialize() {
        return type + "|" + user + "|" + (data != null ? data : "");
    }

    /**
     * 反序列化：字符串 → Message
     */
    public static Message deserialize(String line) {
        String[] parts = line.split("\\|", 3); // 最多分 3 部分
        if (parts.length < 2) {
            throw new RuntimeException("消息格式错误: " + line);
        }
        return new Message(parts[0], parts[1], parts.length > 2 ? parts[2] : "");
    }

    public String getType() { return type; }
    public String getUser() { return user; }
    public String getData() { return data; }
}
