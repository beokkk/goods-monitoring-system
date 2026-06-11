package com.inventory.system.aop;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.system.entity.OpLog;
import com.inventory.system.entity.User;
import com.inventory.system.mapper.OpLogMapper;
import com.inventory.system.mapper.UserMapper;
import com.inventory.system.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OpLogMapper opLogMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Around("execution(* com.inventory.system.controller.*.*(..)) && !execution(* com.inventory.system.controller.AdminController.getLogs(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return joinPoint.proceed();

        HttpServletRequest request = attributes.getRequest();
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            saveLog(joinPoint, request, startTime, "SUCCESS");
            return result;
        } catch (Throwable e) {
            saveLog(joinPoint, request, startTime, "FAIL");
            throw e;
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, HttpServletRequest request, long startTime, String status) {
        try {
            OpLog logEntity = new OpLog();

            Long userId = SecurityUtils.getCurrentUserId();
            logEntity.setUserId(userId);
            logEntity.setUserName(getCurrentUserName(userId));
            logEntity.setOperation(joinPoint.getSignature().getName());
            logEntity.setMethod(request.getMethod());

            try {
                String params = objectMapper.writeValueAsString(joinPoint.getArgs());
                logEntity.setParams(params.length() > 500 ? params.substring(0, 500) : params);
            } catch (Exception e) {
                logEntity.setParams("");
            }

            logEntity.setIp(getClientIp(request));
            logEntity.setStatus(status);
            logEntity.setDuration(System.currentTimeMillis() - startTime);
            logEntity.setCreateTime(LocalDateTime.now());

            opLogMapper.insert(logEntity);
        } catch (Exception e) {
            log.error("记录操作日志失败", e);
        }
    }

    private String getCurrentUserName(Long userId) {
        if (userId == null) {
            return "匿名访客";
        }
        try {
            User user = userMapper.selectById(userId);
            return user != null ? user.getNickname() : "未知用户";
        } catch (Exception e) {
            return "未知用户";
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        return (ip == null || ip.isEmpty()) ? request.getRemoteAddr() : ip;
    }
}
