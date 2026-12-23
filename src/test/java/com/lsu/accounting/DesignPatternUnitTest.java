package com.lsu.accounting;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lsu.accounting.common.BizException;
import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.RecordType;
import com.lsu.accounting.enums.UserStatus;
import com.lsu.accounting.pattern.builder.RecordQuery;
import com.lsu.accounting.pattern.factory.ExportStrategyFactory;
import com.lsu.accounting.pattern.state.UserStateContext;
import com.lsu.accounting.pattern.strategy.CsvExportStrategy;
import com.lsu.accounting.pattern.strategy.ExportStrategy;
import com.lsu.accounting.pattern.strategy.JsonExportStrategy;
import com.lsu.accounting.pattern.strategy.TxtExportStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 设计模式核心模块单元测试（状态模式、建造者模式、策略模式、工厂模式）
 */
class DesignPatternUnitTest {

    @Test
    void testStatePatternTransitions() {
        User user = new User();
        user.setStatus(UserStatus.PENDING);

        // 待审核状态禁止登录
        assertThrows(BizException.class, () -> UserStateContext.of(user.getStatus()).checkLogin());

        // 审核通过后允许登录
        UserStateContext.of(user.getStatus()).approve(user);
        assertEquals(UserStatus.APPROVED, user.getStatus());
        assertDoesNotThrow(() -> UserStateContext.of(user.getStatus()).checkLogin());

        // 停用后禁止登录
        UserStateContext.of(user.getStatus()).disable(user);
        assertEquals(UserStatus.DISABLED, user.getStatus());
        assertThrows(BizException.class, () -> UserStateContext.of(user.getStatus()).checkLogin());

        // 重新启用恢复正常
        UserStateContext.of(user.getStatus()).enable(user);
        assertEquals(UserStatus.APPROVED, user.getStatus());
    }

    @Test
    void testBuilderPatternRecordQuery() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        LocalDate end = LocalDate.of(2026, 12, 31);
        RecordQuery query = RecordQuery.builder(1L)
                .type(RecordType.EXPENSE)
                .categoryId(2L)
                .dateRange(start, end)
                .amountRange(new BigDecimal("10.00"), new BigDecimal("500.00"))
                .build();

        assertEquals(1L, query.getUserId());
        assertEquals(RecordType.EXPENSE, query.getType());
        assertEquals(2L, query.getCategoryId());
        assertEquals(start, query.getStartDate());
        assertEquals(end, query.getEndDate());
        assertNotNull(query.toQueryWrapper());
    }

    @Test
    void testExportStrategyAndFactory() {
        ExportStrategyFactory factory = new ExportStrategyFactory(List.of(
                new CsvExportStrategy(),
                new JsonExportStrategy(new ObjectMapper().findAndRegisterModules()),
                new TxtExportStrategy()
        ));

        AccountRecord r = new AccountRecord();
        r.setId(1L);
        r.setRecordDate(LocalDate.of(2026, 12, 10));
        r.setType(RecordType.EXPENSE);
        r.setCategoryName("吃饭");
        r.setAmount(new BigDecimal("28.50"));
        r.setRemark("午餐");

        ExportStrategy csv = factory.getStrategy("csv");
        String csvText = new String(csv.export(List.of(r)), StandardCharsets.UTF_8);
        assertTrue(csvText.contains("吃饭"));
        assertTrue(csvText.contains("28.50"));

        ExportStrategy txt = factory.getStrategy("txt");
        String txtText = new String(txt.export(List.of(r)), StandardCharsets.UTF_8);
        assertTrue(txtText.contains("在线记账导出清单"));

        assertThrows(BizException.class, () -> factory.getStrategy("xml"));
    }
}
