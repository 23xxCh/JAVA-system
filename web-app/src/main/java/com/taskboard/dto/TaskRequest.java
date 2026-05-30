package com.taskboard.dto;

import lombok.Data;

/**
 * 任务请求 DTO — 接收前端传来的任务参数。
 */
@Data
public class TaskRequest {
    private String title;
    private String description;
    private String priority;
    private Long projectId;
    private Long assigneeId;
    private String deadline; // 日期字符串，格式 yyyy-MM-dd HH:mm
}
