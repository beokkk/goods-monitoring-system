package com.inventory.system.service;

import com.inventory.system.common.PageResult;
import com.inventory.system.dto.*;
import com.inventory.system.vo.LoginVO;
import com.inventory.system.vo.UserVO;

public interface UserService {

    LoginVO login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);

    void logout(Long userId);

    UserVO getUserInfo(Long userId);

    void updateUserInfo(Long userId, UserUpdateDTO updateDTO);

    void updatePassword(Long userId, PasswordDTO passwordDTO);

    PageResult<UserVO> getUserList(UserQueryDTO queryDTO);

    void deleteUser(Long userId);

    void updateUserStatus(Long userId, Integer status);

    void resetPassword(Long userId, String newPassword);
}
