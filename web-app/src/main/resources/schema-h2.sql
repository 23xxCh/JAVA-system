-- H2 数据库建表 SQL（兼容 MySQL 模式）
-- 注意：不加双引号，H2 默认不区分大小写

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_username ON users(username);

CREATE TABLE IF NOT EXISTS task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT,
    title VARCHAR(200) NOT NULL,
    description CLOB,
    priority VARCHAR(10) DEFAULT 'MEDIUM',
    status VARCHAR(15) DEFAULT 'TODO',
    assignee_id BIGINT,
    deadline TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_status ON task(status);
CREATE INDEX IF NOT EXISTS idx_assignee ON task(assignee_id);

-- 插入测试用户（密码: 123456，BCrypt 加密）
INSERT INTO users (username, password, nickname) VALUES
('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三'),
('lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四');
