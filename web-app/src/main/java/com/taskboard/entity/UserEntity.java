package com.taskboard.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体 — 对应 MySQL 的 user 表。
 *
 * Java 知识点：
 * - @TableName：MyBatis-Plus 注解，指定对应的数据库表名
 * - @TableId：标记主键字段
 * - @Data：Lombok 注解，自动生成 getter/setter/toString/equals/hashCode
 */
@Data
@TableName("users")
public class UserEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String nickname;

    private LocalDateTime createdAt;
}
