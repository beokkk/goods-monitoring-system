package com.inventory.system.controller;

import com.inventory.system.common.Result;
import com.inventory.system.service.CategoryService;
import com.inventory.system.utils.SecurityUtils;
import com.inventory.system.vo.CategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result<List<CategoryVO>> getCategories() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            System.out.println("获取分类列表，当前用户ID: " + userId); // 打印日志
            return Result.success(categoryService.getUserCategories(userId));
        } catch (Exception e) {
            e.printStackTrace(); // 这一步会在 IDEA 控制台打印具体的错误原因
            return Result.error("服务器内部错误：" + e.getMessage());
        }
    }
}
