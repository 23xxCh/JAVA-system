package com.taskboard.exception;

/**
 * 自定义异常 — 任务不存在时抛出。
 *
 * Java 知识点：
 * - 自定义异常继承 RuntimeException（非受检异常，不需要强制 try-catch）
 * - 如果继承 Exception（受检异常），调用者必须 try-catch 或 throws
 * - 异常类只需要一个 message 构造器就够了
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(String message) {
        super(message);
    }

    public TaskNotFoundException(String taskId) {
        super("任务不存在: " + taskId);
    }
}
