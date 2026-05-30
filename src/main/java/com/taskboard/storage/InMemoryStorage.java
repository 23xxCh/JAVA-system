package com.taskboard.storage;

import com.taskboard.model.Task;
import java.util.ArrayList;
import java.util.List;

/**
 * 内存存储实现 — 数据只存在内存中，程序退出就丢失。
 *
 * Java 知识点：
 * - implements 关键字实现接口
 * - ArrayList 是 List 接口最常用的实现类
 * - 构造器接收外部列表的引用（浅拷贝）
 * - 这是最简单的存储实现，后续版本会换成文件存储
 */
public class InMemoryStorage implements TaskStorage {

    private List<Task> tasks;

    public InMemoryStorage() {
        this.tasks = new ArrayList<>();
    }

    /**
     * 用传入的列表替换当前数据。
     * 注意：这是引用传递，外部修改列表会影响存储。
     */
    @Override
    public void save(List<Task> tasks) {
        this.tasks = new ArrayList<>(tasks); // 创建新 ArrayList，避免引用问题
    }

    @Override
    public List<Task> load() {
        return new ArrayList<>(tasks); // 返回副本，防止外部修改影响内部数据
    }
}
