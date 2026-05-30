package com.taskboard.service;

import com.taskboard.entity.TaskEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 定时提醒服务 — 检查即将到期的任务并发送提醒。
 *
 * Java 知识点：
 * - @Scheduled：定时任务注解，cron 表达式控制执行频率
 * - @Async：异步执行，不阻塞主线程
 * - AtomicInteger：线程安全的计数器（JUC 包）
 * - 用线程池处理提醒，不阻塞主线程
 */
@Service
public class ReminderService {

    @Autowired
    private TaskService taskService;

    // 原子计数器：记录发送了多少条提醒（线程安全）
    private final AtomicInteger reminderCount = new AtomicInteger(0);

    /**
     * 每 30 秒检查一次即将到期的任务。
     * cron: 秒 分 时 日 月 周
     * "0/30 * * * * ?" = 每 30 秒执行一次
     */
    @Scheduled(cron = "0/30 * * * * ?")
    public void checkDeadlines() {
        List<TaskEntity> tasks = taskService.getTasksByStatus("TODO");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime soon = now.plusHours(24); // 24 小时内到期

        for (TaskEntity task : tasks) {
            if (task.getDeadline() != null
                    && task.getDeadline().isAfter(now)
                    && task.getDeadline().isBefore(soon)) {
                sendReminder(task);
            }
        }
    }

    /**
     * 异步发送提醒。
     * @Async 会让方法在 "reminderExecutor" 线程池中执行，不阻塞当前线程。
     */
    @Async("reminderExecutor")
    public void sendReminder(TaskEntity task) {
        int count = reminderCount.incrementAndGet();
        System.out.println("[提醒 #" + count + "] 任务 \"" + task.getTitle()
                + "\" 将在 " + task.getDeadline() + " 到期！");
        // 实际项目中：发邮件、发站内信、发 WebSocket 推送
    }

    /**
     * 获取已发送的提醒数量。
     */
    public int getReminderCount() {
        return reminderCount.get();
    }
}
