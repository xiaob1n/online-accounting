package com.lsu.accounting.pattern.state;

import com.lsu.accounting.common.BizException;

/**
 * 【状态模式】具体状态：已拒绝
 */
public class RejectedState implements UserState {

    @Override
    public void checkLogin() {
        throw new BizException("注册申请已被管理员拒绝，无法登录");
    }
}
