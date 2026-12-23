package com.lsu.accounting.pattern.template;

import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.mapper.AccountRecordMapper;
import org.springframework.stereotype.Component;

/**
 * 【模板方法 + 策略】按天统计（如：2026-12-01, 2026-12-02）
 */
@Component
public class DailyStatStrategy extends AbstractStatTemplate {

    public DailyStatStrategy(AccountRecordMapper recordMapper) {
        super(recordMapper);
    }

    @Override
    public String dimension() {
        return "daily";
    }

    @Override
    protected String extractGroupKey(AccountRecord record) {
        return record.getRecordDate().toString();
    }
}
