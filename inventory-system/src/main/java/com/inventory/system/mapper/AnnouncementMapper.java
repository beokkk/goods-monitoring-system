package com.inventory.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.inventory.system.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {

    @Select("SELECT a.*, u.nickname as publisher_name " +
            "FROM announcement a " +
            "LEFT JOIN user u ON a.publisher_id = u.id " +
            "WHERE a.deleted = 0 " +
            "ORDER BY a.is_top DESC, a.publish_time DESC")
    List<Announcement> selectAllWithPublisher();

    @Select("SELECT a.*, u.nickname as publisher_name " +
            "FROM announcement a " +
            "LEFT JOIN user u ON a.publisher_id = u.id " +
            "WHERE a.id = #{id} AND a.deleted = 0")
    Announcement selectByIdWithPublisher(@Param("id") Long id);
}
