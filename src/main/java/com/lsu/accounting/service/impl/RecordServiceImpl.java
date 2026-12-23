package com.lsu.accounting.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsu.accounting.common.BizException;
import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.entity.Category;
import com.lsu.accounting.mapper.AccountRecordMapper;
import com.lsu.accounting.pattern.builder.RecordQuery;
import com.lsu.accounting.pattern.factory.ExportStrategyFactory;
import com.lsu.accounting.pattern.factory.StatStrategyFactory;
import com.lsu.accounting.pattern.strategy.ExportStrategy;
import com.lsu.accounting.pattern.template.StatResultItem;
import com.lsu.accounting.service.CategoryService;
import com.lsu.accounting.service.RecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 记账流水、统计与导出服务实现类
 */
@Service
public class RecordServiceImpl extends ServiceImpl<AccountRecordMapper, AccountRecord> implements RecordService {

    private final CategoryService categoryService;
    private final StatStrategyFactory statStrategyFactory;
    private final ExportStrategyFactory exportStrategyFactory;

    public RecordServiceImpl(CategoryService categoryService,
                             StatStrategyFactory statStrategyFactory,
                             ExportStrategyFactory exportStrategyFactory) {
        this.categoryService = categoryService;
        this.statStrategyFactory = statStrategyFactory;
        this.exportStrategyFactory = exportStrategyFactory;
    }

    @Override
    @Transactional
    public AccountRecord create(Long userId, Long categoryId, BigDecimal amount, LocalDate recordDate, String remark) {
        Category category = categoryService.getOwnedCategory(userId, categoryId);
        AccountRecord record = new AccountRecord();
        record.setUserId(userId);
        record.setCategoryId(category.getId());
        record.setCategoryName(category.getName());
        record.setType(category.getType());
        record.setAmount(amount);
        record.setRecordDate(recordDate != null ? recordDate : LocalDate.now());
        record.setRemark(remark);
        save(record);
        return record;
    }

    @Override
    @Transactional
    public AccountRecord update(Long userId, Long recordId, Long categoryId, BigDecimal amount, LocalDate recordDate, String remark) {
        AccountRecord record = getOwnedRecord(userId, recordId);
        if (categoryId != null) {
            Category category = categoryService.getOwnedCategory(userId, categoryId);
            record.setCategoryId(category.getId());
            record.setCategoryName(category.getName());
            record.setType(category.getType());
        }
        if (amount != null) record.setAmount(amount);
        if (recordDate != null) record.setRecordDate(recordDate);
        if (remark != null) record.setRemark(remark);
        updateById(record);
        return record;
    }

    @Override
    @Transactional
    public void delete(Long userId, Long recordId) {
        AccountRecord record = getOwnedRecord(userId, recordId);
        removeById(record.getId());
    }

    @Override
    public List<AccountRecord> query(RecordQuery query) {
        return list(query.toQueryWrapper());
    }

    @Override
    public List<StatResultItem> stat(String dimension, RecordQuery query) {
        return statStrategyFactory.getStrategy(dimension).stat(query);
    }

    @Override
    public ExportData export(String format, RecordQuery query) {
        ExportStrategy strategy = exportStrategyFactory.getStrategy(format);
        List<AccountRecord> records = query(query);
        return new ExportData(strategy.contentType(), strategy.format(), strategy.export(records));
    }

    private AccountRecord getOwnedRecord(Long userId, Long recordId) {
        AccountRecord record = lambdaQuery()
                .eq(AccountRecord::getId, recordId)
                .eq(AccountRecord::getUserId, userId)
                .one();
        if (record == null) {
            throw new BizException("记账记录不存在或无权操作");
        }
        return record;
    }
}
