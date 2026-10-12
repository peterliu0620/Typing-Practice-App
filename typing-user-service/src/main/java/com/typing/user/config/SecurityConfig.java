package com.typing.user.config;

import com.typing.common.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 用户服务自身不处理鉴权（鉴权在网关统一完成），
 * 关闭 Spring Security 默认拦截，仅借用 BCryptPasswordEncoder。
 */
@Configuration
public class SecurityConfig {

    @Value("${typing.jwt.secret}")
    private String jwtSecret;

    @Value("${typing.jwt.expire-hours:168}")
    private long expireHours;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil(jwtSecret, expireHours * 3600 * 1000);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable());
        return http.build();
    }
}
