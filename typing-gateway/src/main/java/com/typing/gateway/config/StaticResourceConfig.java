package com.typing.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;

/**
 * 前端静态资源托管（Vite 构建产物放在 classpath:/static/）。
 * Gateway 是响应式（WebFlux）应用，静态资源通过 WebFlux RouterFunction 提供。
 * 前端使用 hash 路由，因此只需处理 / 、/index.html 和 /assets/**。
 */
@Configuration
public class StaticResourceConfig {

    @Bean
    public RouterFunction<ServerResponse> indexRouter() {
        return RouterFunctions.route(GET("/").or(GET("/index.html")),
                request -> ServerResponse.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .bodyValue(new ClassPathResource("static/index.html")));
    }

    @Bean
    public RouterFunction<ServerResponse> assetRouter() {
        return RouterFunctions.resources("/assets/**", new ClassPathResource("static/assets/"));
    }
}
