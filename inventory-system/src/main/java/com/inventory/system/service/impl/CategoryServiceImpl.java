package com.inventory.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.inventory.system.dto.CategoryDTO;
import com.inventory.system.entity.Category;
import com.inventory.system.mapper.CategoryMapper;
import com.inventory.system.service.CategoryService;
import com.inventory.system.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryVO addCategory(Long userId, CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setUserId(userId);
        categoryMapper.insert(category);
        return convertToVO(category);
    }

    @Override
    @Transactional
    public CategoryVO updateCategory(Long userId, CategoryDTO categoryDTO) {
        Category category = categoryMapper.selectById(categoryDTO.getId());
        if (category == null || !category.getUserId().equals(userId)) {
            throw new RuntimeException("分类不存在或无权限");
        }
        BeanUtils.copyProperties(categoryDTO, category);
        categoryMapper.updateById(category);
        return convertToVO(category);
    }

    @Override
    @Transactional
    public void deleteCategory(Long userId, Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || !category.getUserId().equals(userId)) {
            throw new RuntimeException("分类不存在或无权限");
        }
        categoryMapper.deleteById(categoryId);
    }

    @Override
    public List<CategoryVO> getUserCategories(Long userId) {
        // 查询当前用户的所有分类
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().eq(Category::getUserId, userId)
        );
        return categories.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public CategoryVO getCategoryDetail(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        return convertToVO(category);
    }

    private CategoryVO convertToVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }
}
