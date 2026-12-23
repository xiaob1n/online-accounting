package com.lsu.accounting.pattern.strategy;

import com.lsu.accounting.entity.AccountRecord;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 【策略模式】具体导出策略：CSV 格式
 */
@Component
public class CsvExportStrategy implements ExportStrategy {

    @Override
    public String format() {
        return "csv";
    }

    @Override
    public String contentType() {
        return "text/csv;charset=UTF-8";
    }

    @Override
    public byte[] export(List<AccountRecord> records) {
        StringBuilder sb = new StringBuilder("\uFEFFID,日期,类型,分类,金额,备注\n");
        for (AccountRecord r : records) {
            sb.append(r.getId()).append(",")
              .append(r.getRecordDate()).append(",")
              .append(r.getType()).append(",")
              .append(escapeCsv(r.getCategoryName())).append(",")
              .append(r.getAmount()).append(",")
              .append(escapeCsv(r.getRemark())).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
