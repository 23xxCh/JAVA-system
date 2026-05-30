package com.taskboard.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 限时任务抢夺服务 — 多人抢一个任务，先到先得。
 *
 * Java 知识点：
 * - ConcurrentHashMap：线程安全的 HashMap
 * - putIfAbsent：原子操作，如果 key 不存在则放入
 * - 这是简化版实现，生产环境应该用 Redis 分布式锁
 */
@Service
public class TaskGrabService {

    @Autowired
    private TaskService taskService;

    // taskId → 抢到的用户 ID（用 ConcurrentHashMap 保证线程安全）
    private final Map<Long, Long> grabLocks = new ConcurrentHashMap<>();

    /**
     * 抢夺任务。
     * @return true=抢到了，false=被人抢走了
     */
    public boolean grabTask(Long taskId, Long userId) {
        // putIfAbsent 是原子操作：
        // 如果 taskId 还没被抢，放入 userId，返回 null（成功）
        // 如果 taskId 已经被抢，不放入，返回之前的 userId（失败）
        Long previous = grabLocks.putIfAbsent(taskId, userId);

        if (previous == null) {
            // 抢到了！更新任务状态
            taskService.moveTask(taskId, "IN_PROGRESS");
            return true;
        }

        // 没抢到
        return false;
    }

    /**
     * 释放锁（任务完成后）。
     */
    public void releaseLock(Long taskId) {
        grabLocks.remove(taskId);
    }
}
