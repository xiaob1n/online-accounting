package com.lsu.accounting.pattern.observer;

import com.lsu.accounting.enums.UserStatus;
import org.springframework.context.ApplicationEvent;

/**
 * 【观察者模式】用户账号状态变更事件
 */
public class UserStatusChangedEvent extends ApplicationEvent {

    private final Long userId;
    private final String username;
    private final UserStatus oldStatus;
    private final UserStatus newStatus;
    private final String action;

    public UserStatusChangedEvent(Object source, Long userId, String username,
                                  UserStatus oldStatus, UserStatus newStatus, String action) {
        super(source);
        this.userId = userId;
        this.username = username;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.action = action;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public UserStatus getOldStatus() { return oldStatus; }
    public UserStatus getNewStatus() { return newStatus; }
    public String getAction() { return action; }
}
