package com.lsu.accounting.pattern.state;

import com.lsu.accounting.common.BizException;
import com.lsu.accounting.entity.User;

/**
 * 【状态模式】用户账号抽象状态接口
 * 封装不同状态下允许的操作与状态流转规则，消除 Service 中的 if-else 嵌套
 */
public interface UserState {

    /** 校验当前状态是否允许登录 */
    default void checkLogin() {
        throw new BizException("当前账号状态不可登录");
    }

    /** 审核通过 */
    default void approve(User user) {
        throw new BizException("当前状态不支持审核通过操作");
    }

    /** 审核拒绝 */
    default void reject(User user) {
        throw new BizException("当前状态不支持审核拒绝操作");
    }

    /** 停用账号 */
    default void disable(User user) {
        throw new BizException("当前状态不支持停用操作");
    }

    /** 重新启用账号 */
    default void enable(User user) {
        throw new BizException("当前状态不支持启用操作");
    }
}
