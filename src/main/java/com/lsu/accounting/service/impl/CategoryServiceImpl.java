package com.lsu.accounting.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsu.accounting.common.BizException;
import com.lsu.accounting.entity.Category;
import com.lsu.accounting.enums.RecordType;
import com.lsu.accounting.mapper.CategoryMapper;
import com.lsu.accounting.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 收支分类管理服务实现类
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    @Transactional
    public Category create(Long userId, String name, RecordType type) {
        Category category = new Category();
        category.setUserId(userId);
        category.setName(name);
        category.setType(type);
        save(category);
        return category;
    }

    @Override
    @Transactional
    public Category update(Long userId, Long categoryId, String name, RecordType type) {
        Category category = getOwnedCategory(userId, categoryId);
        category.setName(name);
        if (type != null) {
            category.setType(type);
        }
        updateById(category);
        return category;
    }

    @Override
    @Transactional
    public void delete(Long userId, Long categoryId) {
        Category category = getOwnedCategory(userId, categoryId);
        removeById(category.getId());
    }

    @Override
    public List<Category> list(Long userId, RecordType type) {
        return lambdaQuery()
                .eq(Category::getUserId, userId)
                .eq(type != null, Category::getType, type)
                .list();
    }

    @Override
    public Category getOwnedCategory(Long userId, Long categoryId) {
        Category category = lambdaQuery()
                .eq(Category::getId, categoryId)
                .eq(Category::getUserId, userId)
                .one();
        if (category == null) {
            throw new BizException("分类不存在或无权操作");
        }
        return category;
    }
}
