package com.taskboard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskboard.entity.TaskEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 任务 Mapper — 继承 BaseMapper + 自定义查询。
 */
@Mapper
public interface TaskMapper extends BaseMapper<TaskEntity> {

    /**
     * 自定义查询：按状态和截止时间排序。
     *
     * Java 知识点：
     * - @Select 注解直接写 SQL
     * - MyBatis 会自动把结果映射成 TaskEntity 对象
     * - 这是复杂 SQL 的练习：子查询、JOIN、排序
     */
    @Select("SELECT * FROM task WHERE status = #{status} ORDER BY " +
            "CASE priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'LOW' THEN 3 END, " +
            "deadline ASC NULLS LAST")
    List<TaskEntity> findByStatusOrderByPriority(String status);

    /**
     * 查询某用户的所有待办任务。
     */
    @Select("SELECT * FROM task WHERE assignee_id = #{userId} AND status != 'DONE' " +
            "ORDER BY deadline ASC NULLS LAST")
    List<TaskEntity> findUserTodoTasks(Long userId);
}
