package com.inventory.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.inventory.system.entity.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface ItemMapper extends BaseMapper<Item> {

    @Select("SELECT i.*, c.name as category_name, l.name as location_name " +
            "FROM item i " +
            "LEFT JOIN category c ON i.category_id = c.id " +
            "LEFT JOIN location l ON i.location_id = l.id " +
            "WHERE i.id = #{id} AND i.deleted = 0")
    Item selectItemDetail(@Param("id") Long id);

    @Select("SELECT i.*, c.name as category_name, l.name as location_name, " +
            "DATEDIFF(i.expiry_date, CURDATE()) as days_remaining " +
            "FROM item i " +
            "LEFT JOIN category c ON i.category_id = c.id " +
            "LEFT JOIN location l ON i.location_id = l.id " +
            "WHERE i.user_id = #{userId} AND i.deleted = 0 " +
            "ORDER BY i.expiry_date ASC")
    List<Item> selectItemListByUserId(@Param("userId") Long userId);

    @Select("SELECT i.*, c.name as category_name, l.name as location_name, " +
            "DATEDIFF(i.expiry_date, CURDATE()) as days_remaining " +
            "FROM item i " +
            "LEFT JOIN category c ON i.category_id = c.id " +
            "LEFT JOIN location l ON i.location_id = l.id " +
            "WHERE i.user_id = #{userId} AND i.status = #{status} AND i.deleted = 0 " +
            "ORDER BY i.expiry_date ASC")
    List<Item> selectByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Select("SELECT i.*, c.name as category_name, l.name as location_name, " +
            "DATEDIFF(i.expiry_date, CURDATE()) as days_remaining " +
            "FROM item i " +
            "LEFT JOIN category c ON i.category_id = c.id " +
            "LEFT JOIN location l ON i.location_id = l.id " +
            "WHERE i.user_id = #{userId} AND i.status IN (1, 2) AND i.deleted = 0 " +
            "AND DATEDIFF(i.expiry_date, CURDATE()) <= IFNULL(i.remind_days, c.default_remind_days, 30) " +
            "ORDER BY i.expiry_date ASC")
    List<Item> selectExpiringItems(@Param("userId") Long userId);

    @Select("SELECT i.*, c.name as category_name, l.name as location_name, " +
            "DATEDIFF(i.expiry_date, CURDATE()) as days_remaining " +
            "FROM item i " +
            "LEFT JOIN category c ON i.category_id = c.id " +
            "LEFT JOIN location l ON i.location_id = l.id " +
            "WHERE i.user_id = #{userId} AND i.status = 3 AND i.deleted = 0 " +
            "ORDER BY i.expiry_date ASC")
    List<Item> selectExpiredItems(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM item WHERE user_id = #{userId} AND deleted = 0")
    Long countActiveItems(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM item WHERE user_id = #{userId} AND deleted = 0 " +
            "AND status != 3 AND expiry_date IS NOT NULL " +
            "AND DATEDIFF(expiry_date, CURDATE()) BETWEEN 0 AND 30")
    Long countExpiringItems(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM item WHERE user_id = #{userId} AND deleted = 0 " +
            "AND expiry_date IS NOT NULL AND expiry_date < CURDATE()")
    Long countExpiredItems(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM item WHERE user_id = #{userId} AND deleted = 0 AND status = 4")
    Long countUsedUpItems(@Param("userId") Long userId);

    @Update("UPDATE item SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Select("SELECT * FROM item WHERE deleted = 0 AND status IN (1, 2)")
    List<Item> selectAllActiveItems();

    @Select("SELECT i.*, DATEDIFF(i.expiry_date, CURDATE()) as days_remaining " +
            "FROM item i " +
            "LEFT JOIN category c ON i.category_id = c.id " +
            "WHERE i.user_id = #{userId} AND i.deleted = 0 " +
            "AND i.status IN (1, 2, 3) " +
            "ORDER BY i.expiry_date ASC")
    List<Item> selectExportItems(@Param("userId") Long userId);

    @Select("SELECT c.name as name, COUNT(i.id) as count " +
            "FROM category c " +
            "LEFT JOIN item i ON c.id = i.category_id AND i.user_id = #{userId} AND i.deleted = 0 " +
            "WHERE (c.user_id = #{userId} OR c.user_id IS NULL) " +
            "GROUP BY c.id, c.name " +
            "HAVING COUNT(i.id) > 0")
    List<Map<String, Object>> getCategoryDistribution(@Param("userId") Long userId);

    @Select("SELECT l.name as name, COUNT(i.id) as count " +
            "FROM location l " +
            "LEFT JOIN item i ON l.id = i.location_id AND i.user_id = #{userId} AND i.deleted = 0 " +
            "WHERE (l.user_id = #{userId} OR l.user_id IS NULL) " +
            "GROUP BY l.id, l.name " +
            "HAVING COUNT(i.id) > 0")
    List<Map<String, Object>> getLocationDistribution(@Param("userId") Long userId);

    @Select("SELECT DATE(i.expiry_date) as date, COUNT(*) as count " +
            "FROM item i " +
            "WHERE i.user_id = #{userId} " +
            "AND i.expiry_date IS NOT NULL " +
            "AND i.deleted = 0 " +
            "AND i.expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY DATE(i.expiry_date) " +
            "ORDER BY DATE(i.expiry_date) ASC")
    List<Map<String, Object>> getExpiryTrend(@Param("userId") Long userId);
}
