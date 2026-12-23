package com.lsu.accounting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lsu.accounting.enums.RecordType;

/**
 * 收支分类实体类（如：工资收入、奖金收入、吃饭、日常用品等）
 */
@TableName("acc_category")
public class Category {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户ID */
    private Long userId;

    /** 分类名称 */
    private String name;

    /** 收支类型（INCOME / EXPENSE） */
    private RecordType type;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public RecordType getType() { return type; }
    public void setType(RecordType type) { this.type = type; }
}
