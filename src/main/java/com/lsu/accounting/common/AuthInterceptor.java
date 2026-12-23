package com.lsu.accounting.common;

import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.UserRole;
import com.lsu.accounting.pattern.state.UserStateContext;
import com.lsu.accounting.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 轻量级认证与权限拦截器
 * 通过请求头 X-User-Id 识别当前操作用户，并校验账号状态与管理员权限
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_USER_ID = "CURRENT_USER_ID";
    private final UserService userService;

    public AuthInterceptor(UserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new BizException(401, "未登录，请在请求头传入 X-User-Id");
        }
        Long userId = Long.parseLong(userIdHeader);
        User user = userService.getUserOrThrow(userId);
        // 每次请求校验当前状态（如中途被管理员停用则立即拦截）
        UserStateContext.of(user.getStatus()).checkLogin();

        if (request.getRequestURI().startsWith("/api/admin") && user.getRole() != UserRole.ADMIN) {
            throw new BizException(403, "无管理员权限");
        }
        request.setAttribute(ATTR_USER_ID, userId);
        return true;
    }
}
