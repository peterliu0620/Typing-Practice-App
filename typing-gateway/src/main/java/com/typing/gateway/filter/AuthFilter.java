package com.typing.gateway.filter;

import com.typing.common.AuthConstants;
import com.typing.common.BizException;
import com.typing.common.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * 全局鉴权过滤器：
 * 1. 白名单路径直接放行；
 * 2. 其余请求校验 Authorization: Bearer <token>；
 * 3. 校验通过后把 userId / username 写入 Header 转发给下游服务。
 */
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    /** 无需登录的路径（Ant 风格，网关侧匹配） */
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/api/user/register",
            "/api/user/login",
            "/api/content/snippets/**",
            "/api/content/words/**",
            "/api/content/symbols/**",
            "/api/content/chinese/**",
            "/api/content/chars/**",
            "/api/rank/leaderboard",
            "/api/rank/report");

    private final JwtUtil jwtUtil;

    public AuthFilter(@Value("${typing.jwt.secret}") String secret) {
        this.jwtUtil = new JwtUtil(secret, 0);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().pathWithinApplication().value();

        if (isPublic(path)) {
            return chain.filter(exchange);
        }

        String auth = request.getHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return unauthorized(exchange, "未登录或登录已过期");
        }
        try {
            Claims claims = jwtUtil.parseToken(auth.substring(7));
            String userId = claims.getSubject();
            String username = claims.get("username", String.class);
            ServerHttpRequest mutated = request.mutate()
                    .header(AuthConstants.HEADER_USER_ID, userId)
                    .header(AuthConstants.HEADER_USER_NAME, username != null ? username : "")
                    .build();
            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (Exception e) {
            return unauthorized(exchange, "登录已过期，请重新登录");
        }
    }

    private boolean isPublic(String path) {
        return PUBLIC_PATHS.stream().anyMatch(pattern -> matchAnt(pattern, path));
    }

    /**
     * Ant 风格匹配：** 匹配多段（含零段），* 匹配一段内任意字符。
     * 逐字符扫描生成正则，避免"先替换 ** 再把 * 二次替换"导致的规则错乱
     * （例如 /api/content/snippets/** 必须同时匹配 /api/content/snippets 与 /api/content/snippets/19）。
     */
    private boolean matchAnt(String pattern, String path) {
        StringBuilder regex = new StringBuilder();
        int i = 0;
        while (i < pattern.length()) {
            char c = pattern.charAt(i);
            if (c == '*') {
                boolean doubleStar = (i + 1 < pattern.length() && pattern.charAt(i + 1) == '*');
                if (doubleStar) {
                    int starStart = i;
                    i += 2;
                    // 结尾的 /** 表示"零或多段"，因此 /a/** 也要匹配 /a
                    if (i == pattern.length() && starStart > 0 && pattern.charAt(starStart - 1) == '/') {
                        regex.setLength(regex.length() - 1); // 回退已写入的 '/'
                        regex.append("(/.*)?");
                    } else {
                        regex.append(".*");
                    }
                } else {
                    regex.append("[^/]*");
                    i++;
                }
            } else if (c == '.') {
                regex.append("\\.");
                i++;
            } else {
                regex.append(c);
                i++;
            }
        }
        return path.matches(regex.toString());
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        String body = "{\"code\":401,\"message\":\"" + message + "\",\"data\":null}";
        return response.writeWith(Mono.just(
                new DefaultDataBufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8))));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
