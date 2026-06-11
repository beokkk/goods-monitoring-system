package com.inventory.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.inventory.system.common.PageResult;
import com.inventory.system.common.Result;
import com.inventory.system.entity.OpLog;
import com.inventory.system.mapper.OpLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private OpLogMapper opLogMapper;

    @GetMapping("/logs")
    public Result<PageResult<OpLog>> getLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        Page<OpLog> pageParam = new Page<>(page, size);
        QueryWrapper<OpLog> query = new QueryWrapper<>();

        if (startDate != null && !startDate.isEmpty()) {
            query.ge("create_time", LocalDateTime.parse(startDate + "T00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            query.le("create_time", LocalDateTime.parse(endDate + "T23:59:59"));
        }

        query.orderByDesc("create_time");
        Page<OpLog> result = opLogMapper.selectPage(pageParam, query);

        List<OpLog> records = result.getRecords();
        for (OpLog log : records) {
            log.setLevel(log.getStatus());
            log.setModule(getModuleName(log.getOperation()));
            log.setMessage(buildMessage(log));
        }

        return Result.success(new PageResult<>(
                result.getTotal(),
                result.getCurrent(),
                result.getSize(),
                records
        ));
    }

    private String getModuleName(String operation) {
        if (operation == null) return "未知";
        if (operation.toLowerCase().contains("user")) return "用户管理";
        if (operation.toLowerCase().contains("item")) return "物品管理";
        if (operation.toLowerCase().contains("sale")) return "出售管理";
        if (operation.toLowerCase().contains("message")) return "消息管理";
        if (operation.toLowerCase().contains("category")) return "分类管理";
        if (operation.toLowerCase().contains("location")) return "位置管理";
        if (operation.toLowerCase().contains("announcement")) return "公告管理";
        return "其他操作";
    }

    private String buildMessage(OpLog log) {
        StringBuilder msg = new StringBuilder();
        msg.append(log.getUserName()).append(" ");
        msg.append(log.getOperation()).append(" ");
        if (log.getStatus() != null) {
            msg.append("(").append(log.getStatus()).append(")");
        }
        if (log.getDuration() != null) {
            msg.append(" 耗时: ").append(log.getDuration()).append("ms");
        }
        return msg.toString();
    }
}
