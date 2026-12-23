package com.lsu.accounting.pattern.state;

import com.lsu.accounting.common.BizException;
import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.UserStatus;

/**
 * 【状态模式】具体状态：待审核
 */
public class PendingState implements UserState {

    @Override
    public void checkLogin() {
        throw new BizException("账号正在等待管理员审核，暂无法登录");
    }

    @Override
    public void approve(User user) {
        user.setStatus(UserStatus.APPROVED);
    }

    @Override
    public void reject(User user) {
        user.setStatus(UserStatus.REJECTED);
    }
}
