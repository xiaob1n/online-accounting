package com.lsu.accounting.pattern.template;

import java.math.BigDecimal;

/**
 * 统计结果条目（如：维度标签 "2026-12" / "吃饭"，总金额，笔数）
 */
public record StatResultItem(String label, BigDecimal totalAmount, long count) {
}
