package com.inventory.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.inventory.system.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM user WHERE username = #{username} AND deleted = 0")
    User selectByUsername(@Param("username") String username);

    @Select("SELECT * FROM user WHERE phone = #{phone} AND deleted = 0")
    User selectByPhone(@Param("phone") String phone);

    @Update("UPDATE user SET login_fail_count = #{count}, lock_time = #{lockTime} WHERE id = #{userId}")
    void updateLoginFailInfo(@Param("userId") Long userId, @Param("count") Integer count, @Param("lockTime") java.time.LocalDateTime lockTime);

    @Update("UPDATE user SET login_fail_count = 0, lock_time = NULL, last_login_time = #{loginTime} WHERE id = #{userId}")
    void resetLoginFailCount(@Param("userId") Long userId, @Param("loginTime") java.time.LocalDateTime loginTime);
}

