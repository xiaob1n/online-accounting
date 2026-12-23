package com.lsu.accounting.pattern.strategy;

import com.lsu.accounting.entity.AccountRecord;

import java.util.List;

/**
 * 【策略模式】数据导出抽象策略接口
 */
public interface ExportStrategy {

    /** 导出格式标识（如 csv、json、txt） */
    String format();

    /** 响应头 Content-Type */
    String contentType();

    /** 执行导出，返回字节内容 */
    byte[] export(List<AccountRecord> records);
}
