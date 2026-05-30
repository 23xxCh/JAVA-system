package com.taskboard.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 任务点赞服务 — 用 AtomicInteger 计数。
 *
 * Java 知识点：
 * - ConcurrentHashMap：线程安全的 HashMap
 * - AtomicInteger：线程安全的整数，支持原子操作
 * - compareAndSet (CAS)：无锁的线程安全更新
 *
 * 为什么用 AtomicInteger 而不是 synchronized？
 * AtomicInteger 底层用 CAS（Compare And Swap）实现，比加锁性能更好。
 * 适合简单的计数场景。
 */
@Service
public class LikeService {

    // taskId → 点赞数
    private final Map<Long, AtomicInteger> likeCounts = new ConcurrentHashMap<>();

    // taskId → 点赞的用户 ID 集合（防止重复点赞）
    private final Map<Long, ConcurrentHashMap<Long, Boolean>> likedUsers = new ConcurrentHashMap<>();

    /**
     * 点赞任务。
     * @return true=点赞成功，false=已经点过赞
     */
    public boolean like(Long taskId, Long userId) {
        // 获取或创建该任务的点赞记录
        ConcurrentHashMap<Long, Boolean> users = likedUsers
                .computeIfAbsent(taskId, k -> new ConcurrentHashMap<>());

        // 如果用户已经点过赞，返回 false
        if (users.putIfAbsent(userId, Boolean.TRUE) != null) {
            return false;
        }

        // 点赞数 +1（原子操作）
        likeCounts.computeIfAbsent(taskId, k -> new AtomicInteger(0))
                  .incrementAndGet();
        return true;
    }

    /**
     * 取消点赞。
     */
    public boolean unlike(Long taskId, Long userId) {
        ConcurrentHashMap<Long, Boolean> users = likedUsers.get(taskId);
        if (users == null || users.remove(userId) == null) {
            return false; // 没点过赞
        }

        AtomicInteger count = likeCounts.get(taskId);
        if (count != null) {
            count.decrementAndGet();
        }
        return true;
    }

    /**
     * 获取点赞数。
     */
    public int getLikeCount(Long taskId) {
        AtomicInteger count = likeCounts.get(taskId);
        return count != null ? count.get() : 0;
    }
}
