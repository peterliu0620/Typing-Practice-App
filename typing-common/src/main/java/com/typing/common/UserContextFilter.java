package com.typing.common;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 解析网关透传的用户身份 Header，存入当前线程上下文。
 * 所有经网关进入的请求都带有 X-User-Id / X-User-Name。
 * 各服务通过 @ComponentScan 扫描 com.typing.common 即可启用。
 */
@Component
@Order(1)
public class UserContextFilter implements Filter {

    private static final ThreadLocal<Long> CURRENT_USER_ID = new ThreadLocal<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            HttpServletRequest req = (HttpServletRequest) request;
            String userId = req.getHeader(AuthConstants.HEADER_USER_ID);
            if (userId != null && !userId.isBlank()) {
                try {
                    CURRENT_USER_ID.set(Long.parseLong(userId));
                } catch (NumberFormatException ignored) {
                    // 非法 Header 忽略，按未登录处理
                }
            }
            chain.doFilter(request, response);
        } finally {
            CURRENT_USER_ID.remove();
        }
    }

    /** 获取当前登录用户 ID，未登录返回 null */
    public static Long currentUserId() {
        return CURRENT_USER_ID.get();
    }

    /** 获取当前登录用户 ID，未登录抛业务异常 */
    public static Long requireUserId() {
        Long id = CURRENT_USER_ID.get();
        if (id == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        return id;
    }
}
