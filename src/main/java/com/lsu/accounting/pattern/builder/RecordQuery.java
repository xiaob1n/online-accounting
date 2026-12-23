package com.lsu.accounting.pattern.builder;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.enums.RecordType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 【建造者模式】多条件收支查询对象
 * 支持按用户、时间范围、收支类型、分类、金额区间灵活组合查询条件
 */
public class RecordQuery {

    private final Long userId;
    private final RecordType type;
    private final Long categoryId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final BigDecimal minAmount;
    private final BigDecimal maxAmount;

    private RecordQuery(Builder builder) {
        this.userId = builder.userId;
        this.type = builder.type;
        this.categoryId = builder.categoryId;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
        this.minAmount = builder.minAmount;
        this.maxAmount = builder.maxAmount;
    }

    public static Builder builder(Long userId) {
        return new Builder(userId);
    }

    /**
     * 转换为 MyBatis-Plus Lambda 动态查询条件
     */
    public LambdaQueryWrapper<AccountRecord> toQueryWrapper() {
        return new LambdaQueryWrapper<AccountRecord>()
                .eq(AccountRecord::getUserId, userId)
                .eq(type != null, AccountRecord::getType, type)
                .eq(categoryId != null, AccountRecord::getCategoryId, categoryId)
                .ge(startDate != null, AccountRecord::getRecordDate, startDate)
                .le(endDate != null, AccountRecord::getRecordDate, endDate)
                .ge(minAmount != null, AccountRecord::getAmount, minAmount)
                .le(maxAmount != null, AccountRecord::getAmount, maxAmount)
                .orderByDesc(AccountRecord::getRecordDate)
                .orderByDesc(AccountRecord::getId);
    }

    public Long getUserId() { return userId; }
    public RecordType getType() { return type; }
    public Long getCategoryId() { return categoryId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public BigDecimal getMinAmount() { return minAmount; }
    public BigDecimal getMaxAmount() { return maxAmount; }

    /**
     * 静态内部建造者类
     */
    public static class Builder {
        private final Long userId;
        private RecordType type;
        private Long categoryId;
        private LocalDate startDate;
        private LocalDate endDate;
        private BigDecimal minAmount;
        private BigDecimal maxAmount;

        public Builder(Long userId) {
            this.userId = userId;
        }

        public Builder type(RecordType type) {
            this.type = type;
            return this;
        }

        public Builder categoryId(Long categoryId) {
            this.categoryId = categoryId;
            return this;
        }

        public Builder dateRange(LocalDate startDate, LocalDate endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
            return this;
        }

        public Builder amountRange(BigDecimal minAmount, BigDecimal maxAmount) {
            this.minAmount = minAmount;
            this.maxAmount = maxAmount;
            return this;
        }

        public RecordQuery build() {
            return new RecordQuery(this);
        }
    }
}
