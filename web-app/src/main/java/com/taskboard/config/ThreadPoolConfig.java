package com.taskboard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置 — 用于异步处理提醒、通知等任务。
 *
 * Java 知识点：
 * - @EnableAsync：启用异步方法支持
 * - ThreadPoolExecutor：Java 线程池的核心类
 * - 核心参数：corePoolSize, maximumPoolSize, queueCapacity
 * - RejectedExecutionHandler：队列满时的拒绝策略
 */
@Configuration
@EnableAsync
public class ThreadPoolConfig {

    /**
     * 任务提醒线程池。
     * corePoolSize=5：常驻 5 个线程
     * maxPoolSize=10：最多 10 个线程
     * queueCapacity=100：任务队列最多 100 个
     */
    @Bean("reminderExecutor")
    public Executor reminderExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("reminder-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 通知线程池 — 处理站内信等通知。
     */
    @Bean("notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("notification-");
        executor.initialize();
        return executor;
    }
}
