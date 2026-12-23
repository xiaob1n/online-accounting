package com.lsu.accounting.pattern.strategy;

import com.lsu.accounting.entity.AccountRecord;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 【策略模式】具体导出策略：纯文本清单格式
 */
@Component
public class TxtExportStrategy implements ExportStrategy {

    @Override
    public String format() {
        return "txt";
    }

    @Override
    public String contentType() {
        return "text/plain;charset=UTF-8";
    }

    @Override
    public byte[] export(List<AccountRecord> records) {
        StringBuilder sb = new StringBuilder("=== 在线记账导出清单 ===\n");
        for (AccountRecord r : records) {
            sb.append(String.format("[%s] %s | %s | ¥%s | %s%n",
                    r.getRecordDate(),
                    r.getType(),
                    r.getCategoryName(),
                    r.getAmount(),
                    r.getRemark() == null ? "-" : r.getRemark()));
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}
