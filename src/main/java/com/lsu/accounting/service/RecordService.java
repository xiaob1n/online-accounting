package com.lsu.accounting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.pattern.builder.RecordQuery;
import com.lsu.accounting.pattern.template.StatResultItem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 记账流水、统计与导出服务接口
 */
public interface RecordService extends IService<AccountRecord> {

    /** 新增记账流水 */
    AccountRecord create(Long userId, Long categoryId, BigDecimal amount, LocalDate recordDate, String remark);

    /** 修改记账流水 */
    AccountRecord update(Long userId, Long recordId, Long categoryId, BigDecimal amount, LocalDate recordDate, String remark);

    /** 删除记账流水 */
    void delete(Long userId, Long recordId);

    /** 多条件查询 */
    List<AccountRecord> query(RecordQuery query);

    /** 按维度统计（工厂模式 + 模板方法 + 策略模式） */
    List<StatResultItem> stat(String dimension, RecordQuery query);

    /** 按格式导出（工厂模式 + 策略模式） */
    ExportData export(String format, RecordQuery query);

    record ExportData(String contentType, String format, byte[] content) {}
}
