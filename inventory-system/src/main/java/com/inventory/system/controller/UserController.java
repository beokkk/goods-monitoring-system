package com.inventory.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.inventory.system.common.Result;
import com.inventory.system.entity.User;
import com.inventory.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/admin/users")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping
    public Result<Page<User>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        QueryWrapper<User> query = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            query.and(wrapper -> wrapper
                    .like("username", keyword)
                    .or()
                    .like("email", keyword));
        }
        query.orderByDesc("create_time");
        return Result.success(userMapper.selectPage(pageParam, query));
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        return Result.success(user);
    }

    @PutMapping("/{id}/status")
    public Result<Void> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean enabled = (boolean) body.getOrDefault("enabled", true);
        user.setStatus(enabled ? 1 : 0);
        userMapper.updateById(user);
        return Result.success(null);
    }

    @PutMapping("/{id}/reset-password")
    public Result<Map<String, String>> resetUserPassword(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String newPassword = UUID.randomUUID().toString().substring(0, 8);
        user.setPassword(newPassword);
        userMapper.updateById(user);
        Map<String, String> result = new HashMap<>();
        result.put("password", newPassword);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userMapper.deleteById(id);
        return Result.success(null);
    }
}
