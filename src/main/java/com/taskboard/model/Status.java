package com.taskboard.model;

/**
 * 任务状态枚举。
 *
 * Java 知识点：
 * - 枚举可以有自定义字段和方法
 * - 枚举的 ordinal() 返回声明顺序（0, 1, 2...），但不建议依赖它
 * - 这里用 label 字段提供中文显示
 */
public enum Status {

    TODO("待办"),
    IN_PROGRESS("进行中"),
    DONE("已完成");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
