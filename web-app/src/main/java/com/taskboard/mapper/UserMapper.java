package com.taskboard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskboard.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper — 继承 BaseMapper 自动拥有 CRUD 方法。
 *
 * Java 知识点：
 * - BaseMapper<T>：MyBatis-Plus 提供的基础接口
 * - 继承它后，自动拥有 selectById, insert, updateById, deleteById 等方法
 * - @Mapper：告诉 MyBatis 这是一个数据访问接口，会自动生成实现类
 */
@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
    // 不需要写任何方法，BaseMapper 已经提供了所有基础操作
    // 如果需要自定义 SQL，可以用 @Select 注解或 XML 配置
}
