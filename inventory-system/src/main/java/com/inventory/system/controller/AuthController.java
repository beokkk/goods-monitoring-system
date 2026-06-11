package com.inventory.system.controller;

import com.inventory.system.common.Result;
import com.inventory.system.dto.LoginDTO;
import com.inventory.system.dto.PasswordDTO;
import com.inventory.system.dto.RegisterDTO;
import com.inventory.system.dto.UserUpdateDTO;
import com.inventory.system.service.UserService;
import com.inventory.system.utils.SecurityUtils;
import com.inventory.system.vo.LoginVO;
import com.inventory.system.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Validated LoginDTO loginDTO) {
        return Result.success(userService.login(loginDTO));
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = SecurityUtils.getCurrentUserId();
        userService.logout(userId);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<UserVO> getUserInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(userService.getUserInfo(userId));
    }

    @PutMapping("/info")
    public Result<Void> updateUserInfo(@RequestBody UserUpdateDTO updateDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        userService.updateUserInfo(userId, updateDTO);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody @Validated PasswordDTO passwordDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        userService.updatePassword(userId, passwordDTO);
        return Result.success();
    }
}
