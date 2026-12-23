package com.lsu.accounting.pattern.strategy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lsu.accounting.common.BizException;
import com.lsu.accounting.entity.AccountRecord;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 【策略模式】具体导出策略：JSON 格式
 */
@Component
public class JsonExportStrategy implements ExportStrategy {

    private final ObjectMapper objectMapper;

    public JsonExportStrategy(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String format() {
        return "json";
    }

    @Override
    public String contentType() {
        return "application/json;charset=UTF-8";
    }

    @Override
    public byte[] export(List<AccountRecord> records) {
        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(records);
            return json.getBytes(StandardCharsets.UTF_8);
        } catch (JsonProcessingException e) {
            throw new BizException("JSON 导出失败: " + e.getMessage());
        }
    }
}
