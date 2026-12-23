package com.lsu.accounting.pattern.template;

import com.lsu.accounting.pattern.builder.RecordQuery;

import java.util.List;

/**
 * 【策略模式】数据统计策略接口
 */
public interface StatStrategy {

    /** 统计维度标识（monthly / daily / category） */
    String dimension();

    /** 执行统计 */
    List<StatResultItem> stat(RecordQuery query);
}
