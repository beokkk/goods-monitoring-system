package com.inventory.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.inventory.system.entity.ReminderLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ReminderLogMapper extends BaseMapper<ReminderLog> {

    @Select("SELECT * FROM reminder_log WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<ReminderLog> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM reminder_log WHERE user_id = #{userId} AND is_read = 0")
    Long countUnreadByUserId(@Param("userId") Long userId);

    @Update("UPDATE reminder_log SET is_read = 1, read_time = NOW() WHERE id = #{id} AND user_id = #{userId}")
    void markAsRead(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE reminder_log SET is_read = 1, read_time = NOW() WHERE user_id = #{userId} AND is_read = 0")
    void markAllAsRead(@Param("userId") Long userId);

    @Select("SELECT * FROM reminder_log WHERE user_id = #{userId} AND item_id = #{itemId} AND remind_type = #{remindType} " +
            "AND DATE(create_time) = CURDATE()")
    ReminderLog selectTodayReminder(@Param("userId") Long userId, @Param("itemId") Long itemId, @Param("remindType") Integer remindType);

    @Select("SELECT COUNT(*) FROM reminder_log WHERE item_id = #{itemId} AND remind_type = #{remindType}")
    Long countByItemIdAndType(@Param("itemId") Long itemId, @Param("remindType") Integer remindType);
}
