package com.typing.content;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {"com.typing.content", "com.typing.common"})
@EnableJpaRepositories(basePackages = "com.typing.content")
public class ContentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContentServiceApplication.class, args);
        System.out.println(">>> typing-content-service 启动成功: http://localhost:8082");
    }
}
