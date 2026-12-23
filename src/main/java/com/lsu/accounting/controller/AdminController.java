package com.lsu.accounting.controller;

import com.lsu.accounting.common.Result;
import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.UserStatus;
import com.lsu.accounting.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员控制器（用户注册审核与账号停用/启用）
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    /** 查询用户列表（可按状态筛选） */
    @GetMapping
    public Result<List<User>> list(@RequestParam(required = false) UserStatus status) {
        return Result.ok(userService.listUsers(status));
    }

    /** 审核通过个人用户注册请求 */
    @PostMapping("/{id}/approve")
    public Result<User> approve(@PathVariable Long id) {
        return Result.ok(userService.approveUser(id));
    }

    /** 审核拒绝个人用户注册请求 */
    @PostMapping("/{id}/reject")
    public Result<User> reject(@PathVariable Long id) {
        return Result.ok(userService.rejectUser(id));
    }

    /** 停用个人用户账号 */
    @PostMapping("/{id}/disable")
    public Result<User> disable(@PathVariable Long id) {
        return Result.ok(userService.disableUser(id));
    }

    /** 启用个人用户账号 */
    @PostMapping("/{id}/enable")
    public Result<User> enable(@PathVariable Long id) {
        return Result.ok(userService.enableUser(id));
    }
}
