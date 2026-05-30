# JAVA-system

多人协作在线任务看板 — 从 CLI 到 Spring Boot 的 5 版本迭代 Java 学习项目。

## 项目结构

- `src/main/java/com/taskboard/` — Version 1-3 纯 Java 代码（CLI / 文件持久化 / Socket 网络）
- `web-app/` — Version 4-5 Spring Boot Web 应用（MyBatis-Plus + H2 + JWT）
- `data/` — Version 2 文件存储目录

## 技术栈

- Java 17, Spring Boot 3.2.5, MyBatis-Plus 3.5.5
- H2 内嵌数据库（开发用）
- Spring Security + JWT 认证
- Lombok, Maven 3.9.6

## 运行方式

```bash
cd web-app
mvn spring-boot:run
# 访问 http://localhost:8081
```

## Agent skills

### Issue tracker

GitHub Issues — repository `23xxCh/JAVA-system`. See `docs/agents/issue-tracker.md`.

### Triage labels

Five canonical labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context — one `CONTEXT.md` at repo root. See `docs/agents/domain.md`.
