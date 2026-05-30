package com.taskboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 启动类。
 *
 * Java 知识点：
 * - @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan
 * - 它会自动扫描当前包及子包下的所有 @Component, @Service, @Controller 等注解的类
 * - SpringApplication.run() 启动内嵌的 Tomcat 服务器
 */
@SpringBootApplication
public class TaskBoardApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskBoardApplication.class, args);
    }
}
