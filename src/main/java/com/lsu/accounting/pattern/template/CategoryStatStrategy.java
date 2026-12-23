package com.lsu.accounting.pattern.template;

import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.mapper.AccountRecordMapper;
import org.springframework.stereotype.Component;

/**
 * 【模板方法 + 策略】按分类统计（如：工资收入、吃饭、日常用品）
 */
@Component
public class CategoryStatStrategy extends AbstractStatTemplate {

    public CategoryStatStrategy(AccountRecordMapper recordMapper) {
        super(recordMapper);
    }

    @Override
    public String dimension() {
        return "category";
    }

    @Override
    protected String extractGroupKey(AccountRecord record) {
        return record.getCategoryName();
    }
}
