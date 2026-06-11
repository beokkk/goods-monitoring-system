package com.inventory.system.service;

import com.inventory.system.dto.CategoryDTO;
import com.inventory.system.vo.CategoryVO;
import java.util.List;

public interface CategoryService {

    // 新增分类
    CategoryVO addCategory(Long userId, CategoryDTO categoryDTO);

    // 更新分类
    CategoryVO updateCategory(Long userId, CategoryDTO categoryDTO);

    // 删除分类
    void deleteCategory(Long userId, Long categoryId);

    // 【修改点】：方法名改为 getUserCategories，匹配 Controller
    List<CategoryVO> getUserCategories(Long userId);

    // 获取分类详情
    CategoryVO getCategoryDetail(Long categoryId);
}
