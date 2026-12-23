package com.lsu.accounting.pattern.state;

import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.UserStatus;

/**
 * 【状态模式】具体状态：已通过（正常可用）
 */
public class ApprovedState implements UserState {

    @Override
    public void checkLogin() {
        // 正常状态允许登录，无需抛出异常
    }

    @Override
    public void disable(User user) {
        user.setStatus(UserStatus.DISABLED);
    }
}
