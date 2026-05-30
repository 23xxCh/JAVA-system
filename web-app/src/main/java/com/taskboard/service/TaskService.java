package com.taskboard.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskboard.entity.TaskEntity;
import com.taskboard.mapper.TaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务服务 — 处理任务的 CRUD 操作。
 *
 * Java 知识点：
 * - @Transactional：数据库事务注解，方法内所有数据库操作要么全部成功，要么全部回滚
 * - LambdaQueryWrapper：类型安全的查询条件
 * - Service 层负责业务逻辑，Mapper 层负责数据库操作
 */
@Service
public class TaskService {

    @Autowired
    private TaskMapper taskMapper;

    /**
     * 创建任务。
     */
    public TaskEntity createTask(String title, String description, String priority,
                                  Long projectId, Long assigneeId, LocalDateTime deadline) {
        TaskEntity task = new TaskEntity();
        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setStatus("TODO");
        task.setProjectId(projectId);
        task.setAssigneeId(assigneeId);
        task.setDeadline(deadline);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        taskMapper.insert(task);
        return task;
    }

    /**
     * 移动任务到新状态。
     * @Transactional 保证：移动状态 + 更新时间 在同一个事务里。
     * 如果中间出错，两个操作都会回滚。
     */
    @Transactional
    public TaskEntity moveTask(Long taskId, String newStatus) {
        TaskEntity task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }

        task.setStatus(newStatus);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);

        return task;
    }

    /**
     * 编辑任务。
     */
    @Transactional
    public TaskEntity updateTask(Long taskId, String title, String priority) {
        TaskEntity task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }

        if (title != null) task.setTitle(title);
        if (priority != null) task.setPriority(priority);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);

        return task;
    }

    /**
     * 删除任务。
     */
    public void deleteTask(Long taskId) {
        taskMapper.deleteById(taskId);
    }

    /**
     * 获取所有任务。
     */
    public List<TaskEntity> getAllTasks() {
        return taskMapper.selectList(null);
    }

    /**
     * 按状态筛选任务。
     */
    public List<TaskEntity> getTasksByStatus(String status) {
        return taskMapper.findByStatusOrderByPriority(status);
    }

    /**
     * 获取某用户的待办任务。
     */
    public List<TaskEntity> getUserTodoTasks(Long userId) {
        return taskMapper.findUserTodoTasks(userId);
    }

    /**
     * 根据 ID 查找任务。
     */
    public TaskEntity findById(Long taskId) {
        return taskMapper.selectById(taskId);
    }
}
