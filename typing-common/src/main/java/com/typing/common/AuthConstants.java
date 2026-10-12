package com.typing.common;

/**
 * 鉴权相关常量：网关校验 JWT 后，把用户身份写入这两个 Header 转发给下游服务。
 */
public final class AuthConstants {

    private AuthConstants() {}

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_NAME = "X-User-Name";

    /** 不需要登录即可访问的路径前缀（网关白名单） */
    public static final String[] PUBLIC_PATHS = {
            "/api/user/register",
            "/api/user/login",
            "/api/content/**",
            "/api/rank/leaderboard",
            "/api/rank/checkin/calendar",
    };
}
