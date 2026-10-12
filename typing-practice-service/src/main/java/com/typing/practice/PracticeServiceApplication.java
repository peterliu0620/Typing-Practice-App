package com.typing.practice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {"com.typing.practice", "com.typing.common"})
@EnableJpaRepositories(basePackages = "com.typing.practice")
public class PracticeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PracticeServiceApplication.class, args);
        System.out.println(">>> typing-practice-service 启动成功: http://localhost:8083");
    }
}
