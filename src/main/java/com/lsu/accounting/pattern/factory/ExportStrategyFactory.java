package com.lsu.accounting.pattern.factory;

import com.lsu.accounting.common.BizException;
import com.lsu.accounting.pattern.strategy.ExportStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 【工厂模式】导出策略工厂
 * 利用 Spring 依赖注入自动收集所有 ExportStrategy 实现，按格式动态分发
 */
@Component
public class ExportStrategyFactory {

    private final Map<String, ExportStrategy> strategyMap;

    public ExportStrategyFactory(List<ExportStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(s -> s.format().toLowerCase(), Function.identity()));
    }

    public ExportStrategy getStrategy(String format) {
        ExportStrategy strategy = strategyMap.get(format == null ? "" : format.toLowerCase());
        if (strategy == null) {
            throw new BizException("不支持的导出格式: " + format + "，支持格式: " + strategyMap.keySet());
        }
        return strategy;
    }
}
