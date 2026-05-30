package com.taskboard.model;

/**
 * 任务优先级枚举。
 *
 * Java 知识点：
 * - enum 可以有字段和构造器
 * - Enum 已经实现了 Comparable，按声明顺序排序（HIGH < MEDIUM < LOW）
 * - 所以 HIGH 优先级的任务会排在最前面，正好是我们要的
 * - 枚举值是 public static final 的单例
 */
public enum Priority {

    HIGH("高", 3),
    MEDIUM("中", 2),
    LOW("低", 1);

    private final String label;
    private final int weight;

    Priority(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return label;
    }
}
