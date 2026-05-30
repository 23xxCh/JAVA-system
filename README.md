# 多人协作在线任务看板 — Java 学习项目

从单机 CLI → 网络协同 → Spring Boot Web → 高并发调优，5 个版本覆盖 Java 生态全景。

---

## 项目结构

```
JAVA-system/
├── src/main/java/com/taskboard/        # 版本 1-3：纯 Java（无框架）
│   ├── model/
│   │   ├── Task.java                    # 接口
│   │   ├── BaseTask.java               # 抽象类
│   │   ├── DeadlinedTask.java          # 继承
│   │   ├── Priority.java               # 枚举
│   │   ├── Status.java                 # 枚举
│   │   └── User.java                   # 用户（版本2）
│   ├── storage/
│   │   ├── TaskStorage.java            # 存储接口
│   │   ├── InMemoryStorage.java        # 内存存储（版本1）
│   │   └── FileStorage.java           # 文件存储（版本2）
│   ├── service/
│   │   ├── TaskBoard.java             # 核心业务
│   │   └── AuthService.java           # 用户切换（版本2）
│   ├── network/
│   │   ├── Server.java                # Socket 服务端（版本3）
│   │   ├── Client.java                # Socket 客户端（版本3）
│   │   ├── ClientHandler.java         # 连接处理（版本3）
│   │   └── Message.java              # 消息协议（版本3）
│   ├── exception/
│   │   ├── TaskNotFoundException.java # 自定义异常（版本2）
│   │   └── PermissionDeniedException.java
│   ├── util/
│   │   └── Logger.java                # 日志工具（版本2）
│   └── cli/
│       └── TaskBoardApp.java          # CLI 入口（版本1-2）
│
├── web-app/                            # 版本 4-5：Spring Boot
│   ├── pom.xml                         # Maven 配置
│   └── src/main/java/com/taskboard/
│       ├── TaskBoardApplication.java   # 启动类
│       ├── config/
│       │   ├── SecurityConfig.java     # Spring Security
│       │   └── ThreadPoolConfig.java   # 线程池（版本5）
│       ├── entity/
│       │   ├── UserEntity.java         # 用户表
│       │   └── TaskEntity.java         # 任务表
│       ├── mapper/
│       │   ├── UserMapper.java         # MyBatis-Plus
│       │   └── TaskMapper.java
│       ├── service/
│       │   ├── UserService.java        # 用户服务
│       │   ├── TaskService.java        # 任务服务
│       │   ├── JwtService.java         # JWT 工具
│       │   ├── ReminderService.java    # 定时提醒（版本5）
│       │   ├── LikeService.java        # 点赞（版本5）
│       │   └── TaskGrabService.java    # 任务抢夺（版本5）
│       ├── controller/
│       │   ├── AuthController.java     # 认证 API
│       │   └── TaskController.java     # 任务 API
│       ├── dto/
│       │   ├── ApiResponse.java        # 统一响应
│       │   ├── LoginRequest.java
│       │   └── TaskRequest.java
│       └── exception/
│           └── GlobalExceptionHandler.java
```

---

## 版本说明

### 版本 1：CLI 单机单人
**Java 知识点**: 接口、抽象类、继承、枚举、Comparable、Lambda、Stream、Scanner

**运行**:
```bash
# 编译
javac -encoding UTF-8 -d out -sourcepath src/main/java src/main/java/com/taskboard/cli/TaskBoardApp.java

# 运行
java -cp out com.taskboard.cli.TaskBoardApp
```

### 版本 2：本地多人 + 文件持久化
**新增知识点**: 文件 IO、try-with-resources、自定义异常、Gson 序列化

**运行**: 同上（TaskBoardApp 已升级到 v2）

### 版本 3：网络多人在线协同
**新增知识点**: Socket 编程、多线程、ConcurrentHashMap、synchronized

**运行**:
```bash
# 先启动服务器
java -cp out com.taskboard.network.Server

# 再启动客户端（可以开多个终端）
java -cp out com.taskboard.network.Client
```

### 版本 4：Spring Boot Web
**新增知识点**: Spring Boot、MyBatis-Plus、JWT、Spring Security、RESTful API

**运行**:
```bash
# 1. 安装 Maven（如果没有）
# 2. 建库建表
mysql -u root -p < web-app/src/main/resources/schema.sql

# 3. 启动
cd web-app
mvn spring-boot:run

# 4. 浏览器打开 http://localhost:8080
```

### 版本 5：高可用与调优
**新增知识点**: 线程池、AtomicInteger、Redis 分布式锁、@Async、@Scheduled

---

## 知识点速查表

| 概念 | 版本 | 文件 |
|------|------|------|
| 接口 (Interface) | 1 | Task.java, TaskStorage.java |
| 抽象类 (Abstract) | 1 | BaseTask.java |
| 继承 (extends) | 1 | DeadlinedTask.java |
| 枚举 (Enum) | 1 | Priority.java, Status.java |
| Comparable | 1 | BaseTask.java |
| Lambda | 1 | TaskBoard.java |
| Stream API | 1 | TaskBoard.java |
| Scanner + Regex | 1 | TaskBoardApp.java |
| try-with-resources | 2 | FileStorage.java, Logger.java |
| 自定义异常 | 2 | TaskNotFoundException.java |
| 文件 IO | 2 | FileStorage.java, Logger.java |
| Socket 编程 | 3 | Server.java, Client.java |
| 多线程 | 3 | ClientHandler.java |
| ConcurrentHashMap | 3 | ClientHandler.java |
| synchronized | 3 | ClientHandler.java |
| Spring Boot | 4 | TaskBoardApplication.java |
| MyBatis-Plus | 4 | UserMapper.java, TaskMapper.java |
| JWT | 4 | JwtService.java |
| Spring Security | 4 | SecurityConfig.java |
| @Transactional | 4 | TaskService.java |
| @RestControllerAdvice | 4 | GlobalExceptionHandler.java |
| 线程池 | 5 | ThreadPoolConfig.java |
| AtomicInteger | 5 | LikeService.java |
| Redis SETNX | 5 | TaskGrabService.java |
| @Async | 5 | ReminderService.java |
| @Scheduled | 5 | ReminderService.java |
