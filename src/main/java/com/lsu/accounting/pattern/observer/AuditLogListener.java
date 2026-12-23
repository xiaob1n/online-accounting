package com.lsu.accounting.pattern.observer;

import com.lsu.accounting.entity.AuditLog;
import com.lsu.accounting.mapper.AuditLogMapper;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 【观察者模式】审计日志监听器
 * 当用户注册审核、停用/启用等状态变更时自动记录日志，与主业务逻辑解耦
 */
@Component
public class AuditLogListener {

    private final AuditLogMapper auditLogMapper;

    public AuditLogListener(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    @EventListener
    public void onUserStatusChanged(UserStatusChangedEvent event) {
        String detail = String.format("用户[%s]状态由 %s 变更为 %s",
                event.getUsername(), event.getOldStatus(), event.getNewStatus());
        auditLogMapper.insert(new AuditLog(event.getUserId(), event.getAction(), detail));
    }
}
