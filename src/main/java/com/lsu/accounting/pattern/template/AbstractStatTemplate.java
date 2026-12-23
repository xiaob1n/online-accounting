package com.lsu.accounting.pattern.template;

import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.mapper.AccountRecordMapper;
import com.lsu.accounting.pattern.builder.RecordQuery;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 【模板方法模式】数据统计抽象模板类
 * 定义统一统计骨架：1.查询过滤 -> 2.按子类维度提取分组Key -> 3.金额汇总与排序
 */
public abstract class AbstractStatTemplate implements StatStrategy {

    private final AccountRecordMapper recordMapper;

    protected AbstractStatTemplate(AccountRecordMapper recordMapper) {
        this.recordMapper = recordMapper;
    }

    /**
     * 模板方法（final 防止子类破坏算法骨架）
     */
    @Override
    public final List<StatResultItem> stat(RecordQuery query) {
        // 步骤1：根据建造者构造的动态条件查询流水
        List<AccountRecord> records = recordMapper.selectList(query.toQueryWrapper());
        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        // 步骤2：由子类决定分组标签（如月份、日期、分类名）
        Map<String, List<AccountRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(this::extractGroupKey, TreeMap::new, Collectors.toList()));

        // 步骤3：统一汇总每组总金额与笔数
        return grouped.entrySet().stream()
                .map(e -> {
                    BigDecimal sum = e.getValue().stream()
                            .map(AccountRecord::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new StatResultItem(e.getKey(), sum, e.getValue().size());
                })
                .toList();
    }

    /**
     * 抽象原语操作：由具体子类实现分组键提取规则
     */
    protected abstract String extractGroupKey(AccountRecord record);
}
