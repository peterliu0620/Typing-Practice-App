package com.typing.rank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {"com.typing.rank", "com.typing.common"})
@EnableJpaRepositories(basePackages = "com.typing.rank")
public class RankServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RankServiceApplication.class, args);
        System.out.println(">>> typing-rank-service 启动成功: http://localhost:8084");
    }
}
