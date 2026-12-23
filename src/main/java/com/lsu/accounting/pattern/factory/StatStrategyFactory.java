package com.lsu.accounting.pattern.factory;

import com.lsu.accounting.common.BizException;
import com.lsu.accounting.pattern.template.StatStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 【工厂模式】统计策略工厂
 */
@Component
public class StatStrategyFactory {

    private final Map<String, StatStrategy> strategyMap;

    public StatStrategyFactory(List<StatStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(s -> s.dimension().toLowerCase(), Function.identity()));
    }

    public StatStrategy getStrategy(String dimension) {
        StatStrategy strategy = strategyMap.get(dimension == null ? "" : dimension.toLowerCase());
        if (strategy == null) {
            throw new BizException("不支持的统计维度: " + dimension + "，支持维度: " + strategyMap.keySet());
        }
        return strategy;
    }
}
