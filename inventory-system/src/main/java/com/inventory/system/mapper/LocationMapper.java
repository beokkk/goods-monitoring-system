package com.inventory.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.inventory.system.entity.Location;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LocationMapper extends BaseMapper<Location> {

    @Select("SELECT * FROM location WHERE (user_id = #{userId} OR user_id IS NULL) AND deleted = 0")
    List<Location> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM location WHERE user_id IS NULL AND deleted = 0")
    List<Location> selectDefaultLocations();
}
