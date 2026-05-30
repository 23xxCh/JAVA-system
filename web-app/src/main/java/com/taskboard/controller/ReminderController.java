package com.taskboard.controller;

import com.taskboard.dto.ApiResponse;
import com.taskboard.entity.TaskEntity;
import com.taskboard.service.ReminderService;
import com.taskboard.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 提醒控制器 — 查看即将到期的任务。
 */
@RestController
@RequestMapping("/api/reminders")
@CrossOrigin
public class ReminderController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private ReminderService reminderService;

    /**
     * 获取即将到期的任务（24小时内）：GET /api/reminders
     */
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getUpcoming() {
        List<TaskEntity> tasks = taskService.getAllTasks();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime soon = now.plusHours(24);

        List<Map<String, Object>> upcoming = new ArrayList<>();
        for (TaskEntity task : tasks) {
            if (task.getDeadline() != null
                    && task.getDeadline().isAfter(now)
                    && task.getDeadline().isBefore(soon)
                    && !"DONE".equals(task.getStatus())) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", task.getId());
                item.put("title", task.getTitle());
                item.put("deadline", task.getDeadline().format(
                        DateTimeFormatter.ofPattern("MM-dd HH:mm")));
                item.put("hoursLeft", ChronoUnit.HOURS.between(now, task.getDeadline()));
                item.put("status", task.getStatus());
                upcoming.add(item);
            }
        }
        return ApiResponse.success(upcoming);
    }

    /**
     * 系统统计：GET /api/reminders/stats
     */
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("reminderCount", reminderService.getReminderCount());
        stats.put("totalTasks", taskService.getAllTasks().size());
        return ApiResponse.success(stats);
    }
}
