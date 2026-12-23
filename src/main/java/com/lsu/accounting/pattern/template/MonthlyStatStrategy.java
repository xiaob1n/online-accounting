package com.lsu.accounting.pattern.template;

import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.mapper.AccountRecordMapper;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * 【模板方法 + 策略】按月统计（如：2026-01, 2026-02）
 */
@Component
public class MonthlyStatStrategy extends AbstractStatTemplate {

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    public MonthlyStatStrategy(AccountRecordMapper recordMapper) {
        super(recordMapper);
    }

    @Override
    public String dimension() {
        return "monthly";
    }

    @Override
    protected String extractGroupKey(AccountRecord record) {
        return record.getRecordDate().format(MONTH_FMT);
    }
}
