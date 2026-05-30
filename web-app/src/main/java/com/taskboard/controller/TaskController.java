package com.taskboard.controller;

import com.taskboard.dto.ApiResponse;
import com.taskboard.dto.TaskRequest;
import com.taskboard.entity.TaskEntity;
import com.taskboard.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 任务控制器 — 处理任务的增删改查。
 *
 * Java 知识点：
 * - @GetMapping：处理 GET 请求
 * - @PutMapping：处理 PUT 请求（更新）
 * - @DeleteMapping：处理 DELETE 请求
 * - @PathVariable：从 URL 路径中提取参数，如 /api/tasks/{id}
 * - @RequestParam：从查询参数中提取，如 /api/tasks?status=TODO
 */
@RestController
@RequestMapping("/api/tasks")
@CrossOrigin
public class TaskController {

    @Autowired
    private TaskService taskService;

    /**
     * 获取所有任务：GET /api/tasks
     */
    @GetMapping
    public ApiResponse<List<TaskEntity>> getAllTasks() {
        return ApiResponse.success(taskService.getAllTasks());
    }

    /**
     * 创建任务：POST /api/tasks
     */
    @PostMapping
    public ApiResponse<TaskEntity> createTask(@RequestBody TaskRequest request) {
        try {
            LocalDateTime deadline = null;
            if (request.getDeadline() != null && !request.getDeadline().isEmpty()) {
                deadline = LocalDateTime.parse(request.getDeadline(),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            }

            TaskEntity task = taskService.createTask(
                    request.getTitle(),
                    request.getDescription(),
                    request.getPriority(),
                    request.getProjectId(),
                    request.getAssigneeId(),
                    deadline
            );
            return ApiResponse.success(task);
        } catch (Exception e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /**
     * 移动任务状态：PUT /api/tasks/{id}/move?status=IN_PROGRESS
     */
    @PutMapping("/{id}/move")
    public ApiResponse<TaskEntity> moveTask(@PathVariable Long id,
                                             @RequestParam String status) {
        try {
            TaskEntity task = taskService.moveTask(id, status);
            return ApiResponse.success(task);
        } catch (Exception e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /**
     * 编辑任务：PUT /api/tasks/{id}
     */
    @PutMapping("/{id}")
    public ApiResponse<TaskEntity> updateTask(@PathVariable Long id,
                                               @RequestBody TaskRequest request) {
        try {
            TaskEntity task = taskService.updateTask(id, request.getTitle(), request.getPriority());
            return ApiResponse.success(task);
        } catch (Exception e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /**
     * 删除任务：DELETE /api/tasks/{id}
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ApiResponse.success(null);
    }

    /**
     * 按状态查看：GET /api/tasks/status?status=TODO
     */
    @GetMapping("/status")
    public ApiResponse<List<TaskEntity>> getByStatus(@RequestParam String status) {
        return ApiResponse.success(taskService.getTasksByStatus(status));
    }
}
