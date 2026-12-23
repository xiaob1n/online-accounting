package com.lsu.accounting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lsu.accounting.entity.Category;
import com.lsu.accounting.enums.RecordType;

import java.util.List;

/**
 * 收支分类管理服务接口
 */
public interface CategoryService extends IService<Category> {

    /** 新增收支分类 */
    Category create(Long userId, String name, RecordType type);

    /** 修改收支分类 */
    Category update(Long userId, Long categoryId, String name, RecordType type);

    /** 删除收支分类 */
    void delete(Long userId, Long categoryId);

    /** 查询个人收支分类列表 */
    List<Category> list(Long userId, RecordType type);

    /** 获取当前用户所属分类，不存在或无权操作则抛异常 */
    Category getOwnedCategory(Long userId, Long categoryId);
}
