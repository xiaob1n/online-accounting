package com.lsu.accounting.enums;

/**
 * 用户账号状态枚举
 */
public enum UserStatus {
    /** 待审核 */
    PENDING,
    /** 已通过（正常可用） */
    APPROVED,
    /** 已拒绝 */
    REJECTED,
    /** 已停用 */
    DISABLED
}
