package com.lsu.accounting.common;

import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.UserRole;
import com.lsu.accounting.enums.UserStatus;
import com.lsu.accounting.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 系统启动初始化：确保存在默认管理员账号（admin / admin123）
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;

    public DataInitializer(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        if (!userService.lambdaQuery().eq(User::getUsername, "admin").exists()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRole(UserRole.ADMIN);
            admin.setStatus(UserStatus.APPROVED);
            userService.save(admin);
        }
    }
}
