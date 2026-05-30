package com.taskboard.exception;

/**
 * 自定义异常 — 无权限操作时抛出。
 *
 * Java 知识点：
 * - 继承 RuntimeException，属于非受检异常
 * - 业务逻辑异常通常用非受检异常，因为调用者不一定需要处理
 */
public class PermissionDeniedException extends RuntimeException {

    public PermissionDeniedException(String message) {
        super(message);
    }

    public PermissionDeniedException(String user, String action) {
        super("用户 [" + user + "] 无权执行: " + action);
    }
}
