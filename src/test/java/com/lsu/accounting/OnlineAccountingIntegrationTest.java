package com.lsu.accounting;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lsu.accounting.entity.AuditLog;
import com.lsu.accounting.entity.User;
import com.lsu.accounting.mapper.AuditLogMapper;
import com.lsu.accounting.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 在线记账系统端到端集成测试（MockMvc + H2）
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OnlineAccountingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuditLogMapper auditLogMapper;

    @Test
    void testFullAccountingWorkflow() throws Exception {
        // 1. 个人用户注册
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();

        Long aliceId = objectMapper.readTree(regRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 2. 未审核时登录应被拦截
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"123456\"}"))
                .andExpect(jsonPath("$.code").value(400));

        // 3. 管理员审核通过（并验证观察者模式生成审计日志）
        User admin = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
        assertNotNull(admin);
        mockMvc.perform(post("/api/admin/users/" + aliceId + "/approve")
                        .header("X-User-Id", admin.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        assertFalse(auditLogMapper.selectList(new LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getTargetUserId, aliceId)
                .orderByDesc(AuditLog::getOperateTime)).isEmpty());

        // 4. 个人用户添加收入分类与支出分类
        MvcResult catIncomeRes = mockMvc.perform(post("/api/categories")
                        .header("X-User-Id", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"工资收入\",\"type\":\"INCOME\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long salaryCatId = objectMapper.readTree(catIncomeRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        MvcResult catExpenseRes = mockMvc.perform(post("/api/categories")
                        .header("X-User-Id", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"吃饭\",\"type\":\"EXPENSE\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long foodCatId = objectMapper.readTree(catExpenseRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 5. 新增记账流水
        mockMvc.perform(post("/api/records")
                        .header("X-User-Id", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryId\":" + salaryCatId + ",\"amount\":8000,\"recordDate\":\"2026-12-01\",\"remark\":\"12月工资\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/records")
                        .header("X-User-Id", aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryId\":" + foodCatId + ",\"amount\":35.5,\"recordDate\":\"2026-12-10\",\"remark\":\"午饭\"}"))
                .andExpect(status().isOk());

        // 6. 多条件查询（按类型 EXPENSE + 金额区间）
        MvcResult queryRes = mockMvc.perform(get("/api/records")
                        .header("X-User-Id", aliceId)
                        .param("type", "EXPENSE")
                        .param("minAmount", "10")
                        .param("maxAmount", "100"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode records = objectMapper.readTree(queryRes.getResponse().getContentAsString()).path("data");
        assertEquals(1, records.size());

        // 7. 数据统计（按分类、按月）
        mockMvc.perform(get("/api/records/stats")
                        .header("X-User-Id", aliceId)
                        .param("dimension", "category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        mockMvc.perform(get("/api/records/stats")
                        .header("X-User-Id", aliceId)
                        .param("dimension", "monthly"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].label").value("2026-12"));

        // 8. 数据导出（CSV）
        mockMvc.perform(get("/api/records/export")
                        .header("X-User-Id", aliceId)
                        .param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=records.csv"));

        // 9. 管理员停用账号后，用户无法继续操作
        mockMvc.perform(post("/api/admin/users/" + aliceId + "/disable")
                        .header("X-User-Id", admin.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));

        mockMvc.perform(get("/api/records")
                        .header("X-User-Id", aliceId))
                .andExpect(jsonPath("$.code").value(400));
    }
}
