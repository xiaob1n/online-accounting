package com.lsu.accounting.pattern.state;

import com.lsu.accounting.enums.UserStatus;

import java.util.EnumMap;
import java.util.Map;

/**
 * 【状态模式 + 享元映射】根据用户状态枚举获取对应的无状态对象
 */
public class UserStateContext {

    private static final Map<UserStatus, UserState> STATE_MAP = new EnumMap<>(UserStatus.class);

    static {
        STATE_MAP.put(UserStatus.PENDING, new PendingState());
        STATE_MAP.put(UserStatus.APPROVED, new ApprovedState());
        STATE_MAP.put(UserStatus.REJECTED, new RejectedState());
        STATE_MAP.put(UserStatus.DISABLED, new DisabledState());
    }

    public static UserState of(UserStatus status) {
        return STATE_MAP.get(status);
    }
}
