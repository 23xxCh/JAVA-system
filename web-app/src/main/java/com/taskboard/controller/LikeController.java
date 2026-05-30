package com.taskboard.controller;

import com.taskboard.dto.ApiResponse;
import com.taskboard.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 点赞控制器 — 任务点赞/取消点赞。
 */
@RestController
@RequestMapping("/api/tasks/{taskId}/like")
@CrossOrigin
public class LikeController {

    @Autowired
    private LikeService likeService;

    /**
     * 点赞：POST /api/tasks/{taskId}/like?userId=1
     */
    @PostMapping
    public ApiResponse<Map<String, Object>> like(@PathVariable Long taskId,
                                                  @RequestParam Long userId) {
        boolean success = likeService.like(taskId, userId);
        Map<String, Object> data = new HashMap<>();
        data.put("liked", success);
        data.put("likeCount", likeService.getLikeCount(taskId));
        if (!success) {
            return ApiResponse.error(400, "已经点过赞了");
        }
        return ApiResponse.success(data);
    }

    /**
     * 取消点赞：DELETE /api/tasks/{taskId}/like?userId=1
     */
    @DeleteMapping
    public ApiResponse<Map<String, Object>> unlike(@PathVariable Long taskId,
                                                    @RequestParam Long userId) {
        likeService.unlike(taskId, userId);
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", likeService.getLikeCount(taskId));
        return ApiResponse.success(data);
    }

    /**
     * 获取点赞数：GET /api/tasks/{taskId}/like
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> getLikeCount(@PathVariable Long taskId) {
        Map<String, Object> data = new HashMap<>();
        data.put("likeCount", likeService.getLikeCount(taskId));
        return ApiResponse.success(data);
    }
}
