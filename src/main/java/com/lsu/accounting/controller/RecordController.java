package com.lsu.accounting.controller;

import com.lsu.accounting.common.AuthInterceptor;
import com.lsu.accounting.common.Result;
import com.lsu.accounting.entity.AccountRecord;
import com.lsu.accounting.enums.RecordType;
import com.lsu.accounting.pattern.builder.RecordQuery;
import com.lsu.accounting.pattern.template.StatResultItem;
import com.lsu.accounting.service.RecordService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 记账流水、多条件查询、统计与导出控制器
 */
@RestController
@RequestMapping("/api/records")
public class RecordController {

    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    public record RecordRequest(
            @NotNull(message = "分类ID不能为空") Long categoryId,
            @NotNull(message = "金额不能为空") @DecimalMin(value = "0.01", message = "金额必须大于0") BigDecimal amount,
            LocalDate recordDate,
            String remark) {}

    /** 新增收入/支出记录 */
    @PostMapping
    public Result<AccountRecord> create(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                        @Valid @RequestBody RecordRequest req) {
        return Result.ok(recordService.create(userId, req.categoryId(), req.amount(), req.recordDate(), req.remark()));
    }

    /** 修改收入/支出记录 */
    @PutMapping("/{id}")
    public Result<AccountRecord> update(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                        @PathVariable Long id,
                                        @RequestBody RecordRequest req) {
        return Result.ok(recordService.update(userId, id, req.categoryId(), req.amount(), req.recordDate(), req.remark()));
    }

    /** 删除收入/支出记录 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                               @PathVariable Long id) {
        recordService.delete(userId, id);
        return Result.ok();
    }

    /** 多条件查询记账流水（使用建造者模式构建查询条件） */
    @GetMapping
    public Result<List<AccountRecord>> query(
            @RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount) {
        RecordQuery query = buildQuery(userId, type, categoryId, startDate, endDate, minAmount, maxAmount);
        return Result.ok(recordService.query(query));
    }

    /** 数据统计（支持 dimension: monthly / daily / category） */
    @GetMapping("/stats")
    public Result<List<StatResultItem>> stats(
            @RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
            @RequestParam(defaultValue = "monthly") String dimension,
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount) {
        RecordQuery query = buildQuery(userId, type, categoryId, startDate, endDate, minAmount, maxAmount);
        return Result.ok(recordService.stat(dimension, query));
    }

    /** 数据导出（支持 format: csv / json / txt） */
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount) {
        RecordQuery query = buildQuery(userId, type, categoryId, startDate, endDate, minAmount, maxAmount);
        RecordService.ExportData data = recordService.export(format, query);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=records." + data.format())
                .contentType(MediaType.parseMediaType(data.contentType()))
                .body(data.content());
    }

    private RecordQuery buildQuery(Long userId, RecordType type, Long categoryId,
                                   LocalDate startDate, LocalDate endDate,
                                   BigDecimal minAmount, BigDecimal maxAmount) {
        return RecordQuery.builder(userId)
                .type(type)
                .categoryId(categoryId)
                .dateRange(startDate, endDate)
                .amountRange(minAmount, maxAmount)
                .build();
    }
}
