package com.lsu.accounting.pattern.state;

import com.lsu.accounting.common.BizException;
import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.UserStatus;

/**
 * 【状态模式】具体状态：已停用
 */
public class DisabledState implements UserState {

    @Override
    public void checkLogin() {
        throw new BizException("账号已被管理员停用，无法登录");
    }

    @Override
    public void enable(User user) {
        user.setStatus(UserStatus.APPROVED);
    }
}
