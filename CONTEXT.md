# CONTEXT.md — Project Context

## What This Is

A multi-user collaborative task board (simplified Trello/Teambition) built as a Java learning project across 5 incremental versions. Each version introduces new Java concepts while building on the previous one.

## Versions

| Version | Description | Key Java Concepts |
|---------|-------------|-------------------|
| v1 | CLI single-user, in-memory | OOP, interfaces, inheritance, enums, Comparable, Stream API |
| v2 | Local multi-user + file persistence | File I/O, Gson serialization, custom exceptions, try-with-resources |
| v3 | Socket networking + multi-threading | ServerSocket, Thread, ConcurrentHashMap, synchronized, volatile |
| v4 | Spring Boot web + H2 + JWT | Spring MVC, MyBatis-Plus, Spring Security, @Transactional |
| v5 | High availability features | AtomicInteger, ConcurrentHashMap lock, @Async, @Scheduled, thread pools |

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 3.2.5
- **ORM:** MyBatis-Plus 3.5.5
- **Database:** H2 in-memory (MySQL-compatible mode)
- **Auth:** Spring Security + JWT (jjwt 0.12.5)
- **Build:** Maven 3.9.6
- **Utils:** Lombok

## Architecture

- RESTful API design with unified `ApiResponse` wrapper
- `@RestControllerAdvice` global exception handling
- `@Transactional` for multi-step DB operations
- ConcurrentHashMap-based in-memory services for like/grab (simulating Redis distributed locks)
- `@Scheduled` + `@Async` for background reminders

## Current State

- All 5 versions complete and runnable
- Version 4-5 web app runs on port 8081 (port 8080 occupied by Apache)
- H2 in-memory DB (data resets on restart)
- Test accounts: zhangsan/123456, lisi/123456
