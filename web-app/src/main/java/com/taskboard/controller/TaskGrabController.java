package com.taskboard.controller;

import com.taskboard.dto.ApiResponse;
import com.taskboard.service.TaskGrabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 任务抢夺控制器 — 多人抢一个任务，先到先得。
 */
@RestController
@RequestMapping("/api/tasks/{taskId}/grab")
@CrossOrigin
public class TaskGrabController {

    @Autowired
    private TaskGrabService taskGrabService;

    /**
     * 抢夺任务：POST /api/tasks/{taskId}/grab?userId=1
     */
    @PostMapping
    public ApiResponse<Map<String, Object>> grab(@PathVariable Long taskId,
                                                  @RequestParam Long userId) {
        boolean success = taskGrabService.grabTask(taskId, userId);
        Map<String, Object> data = new HashMap<>();
        data.put("grabbed", success);
        if (success) {
            data.put("message", "抢到了！");
        } else {
            data.put("message", "被别人抢走了");
        }
        return ApiResponse.success(data);
    }

    /**
     * 释放锁：DELETE /api/tasks/{taskId}/grab
     */
    @DeleteMapping
    public ApiResponse<Void> release(@PathVariable Long taskId) {
        taskGrabService.releaseLock(taskId);
        return ApiResponse.success(null);
    }
}
