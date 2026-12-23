package com.lsu.accounting.controller;

import com.lsu.accounting.common.Result;
import com.lsu.accounting.entity.User;
import com.lsu.accounting.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器（注册与登录）
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    public record AuthRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password) {}

    /** 个人用户注册 */
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody AuthRequest req) {
        return Result.ok(userService.register(req.username(), req.password()));
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<User> login(@Valid @RequestBody AuthRequest req) {
        return Result.ok(userService.login(req.username(), req.password()));
    }
}
