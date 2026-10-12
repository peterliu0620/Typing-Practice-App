package com.typing.user.controller;

import com.typing.common.Result;
import com.typing.common.UserContextFilter;
import com.typing.user.dto.LoginRequest;
import com.typing.user.dto.LoginVO;
import com.typing.user.dto.RegisterRequest;
import com.typing.user.dto.UserVO;
import com.typing.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 用户接口。除注册/登录外均需网关鉴权（X-User-Id）。
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest req) {
        userService.register(req);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(userService.login(req));
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(userService.me(UserContextFilter.requireUserId()));
    }
}
