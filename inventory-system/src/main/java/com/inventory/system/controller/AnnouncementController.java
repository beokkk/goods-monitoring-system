package com.inventory.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.inventory.system.common.PageResult;
import com.inventory.system.common.Result;
import com.inventory.system.entity.Announcement;
import com.inventory.system.entity.User;
import com.inventory.system.mapper.AnnouncementMapper;
import com.inventory.system.mapper.UserMapper;
import com.inventory.system.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 公告管理 Controller
 * 提供管理员发布公告、查询公告、删除公告的接口
 */
@RestController
@RequestMapping("/admin/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取公告列表（分页）
     */
    @GetMapping
    public Result<PageResult<Announcement>> getAnnouncements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Announcement> pageParam = new Page<>(page, size);
        QueryWrapper<Announcement> query = new QueryWrapper<>();
        query.orderByDesc("is_top", "publish_time");
        Page<Announcement> result = announcementMapper.selectPage(pageParam, query);

        // 填充发布者名称
        List<Announcement> records = result.getRecords();
        for (Announcement announcement : records) {
            if (announcement.getPublisherId() != null) {
                User user = userMapper.selectById(announcement.getPublisherId());
                if (user != null) {
                    announcement.setPublisherName(user.getNickname());
                }
            }
        }

        return Result.success(new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), records));
    }

    /**
     * 发布公告
     */
    @PostMapping
    public Result<Void> createAnnouncement(@RequestBody Announcement announcement) {
        announcement.setPublisherId(SecurityUtils.getCurrentUserId());
        announcement.setPublishTime(LocalDateTime.now());
        announcementMapper.insert(announcement);
        return Result.success(null);
    }

    /**
     * 删除公告（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        Announcement announcement = new Announcement();
        announcement.setId(id);
        announcement.setDeleted(1);
        announcementMapper.updateById(announcement);
        return Result.success(null);
    }
}
