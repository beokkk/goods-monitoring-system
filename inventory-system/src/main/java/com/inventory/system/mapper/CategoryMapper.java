package com.inventory.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.inventory.system.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    @Select("SELECT * FROM category WHERE (user_id = #{userId} OR user_id IS NULL) AND deleted = 0 ORDER BY sort_order ASC")
    List<Category> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM category WHERE user_id IS NULL AND deleted = 0 ORDER BY sort_order ASC")
    List<Category> selectDefaultCategories();
}
