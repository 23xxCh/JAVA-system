package com.taskboard.storage;

import com.taskboard.model.Task;
import java.util.List;

/**
 * 存储接口 — 定义数据持久化的能力。
 *
 * Java 知识点：
 * - 接口实现"依赖倒置"：TaskBoard 不依赖具体的存储实现，只依赖这个接口
 * - 版本 1 用 InMemoryStorage（内存）
 * - 版本 2 可以换成 FileStorage（JSON 文件），TaskBoard 完全不用改
 * - 这就是"面向接口编程"的核心思想
 */
public interface TaskStorage {

    void save(List<Task> tasks);

    List<Task> load();
}
