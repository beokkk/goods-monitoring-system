package com.inventory.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.inventory.system.common.Constants;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.*;
import com.inventory.system.entity.User;
import com.inventory.system.exception.BusinessException;
import com.inventory.system.mapper.UserMapper;
import com.inventory.system.security.UserDetailsImpl;
import com.inventory.system.service.UserService;
import com.inventory.system.utils.JwtUtils;
import com.inventory.system.utils.RedisUtils;
import com.inventory.system.vo.LoginVO;
import com.inventory.system.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    @Transactional
    public LoginVO login(LoginDTO loginDTO) {
        String loginName = StringUtils.hasText(loginDTO.getPhone()) ? loginDTO.getPhone() : loginDTO.getUsername();
        String lockKey = Constants.REDIS_LOGIN_FAIL_PREFIX + loginName;

        User user = userMapper.selectByPhone(loginName);
        if (user == null) {
            user = userMapper.selectByUsername(loginName);
        }

        if (user == null) {
            if (StringUtils.hasText(loginDTO.getUsername())) {
                throw new RuntimeException("账号或密码错误");
            } else {
                throw new RuntimeException("手机号或密码错误");
            }
        }

        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        if (user.getLockTime() != null) {
            long minutesSinceLock = ChronoUnit.MINUTES.between(user.getLockTime(), LocalDateTime.now());
            if (minutesSinceLock < Constants.LOCK_TIME_MINUTES) {
                long remainingMinutes = Constants.LOCK_TIME_MINUTES - minutesSinceLock;
                throw new RuntimeException("账号已锁定，请" + remainingMinutes + "分钟后重试");
            } else {
                userMapper.resetLoginFailCount(user.getId(), null);
            }
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginName, loginDTO.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

            userMapper.resetLoginFailCount(user.getId(), LocalDateTime.now());
            redisUtils.delete(lockKey);

            String token = jwtUtils.generateToken(userDetails.getId(), userDetails.getUsername(), userDetails.getRole());

            redisUtils.set(Constants.REDIS_TOKEN_PREFIX + userDetails.getId(), token, 1, TimeUnit.DAYS);

            LoginVO loginVO = new LoginVO();
            loginVO.setToken(token);
            loginVO.setTokenType("Bearer");
            loginVO.setExpiresIn(Constants.TOKEN_EXPIRATION / 1000);
            loginVO.setUserInfo(convertToVO(user));

            return loginVO;
        } catch (BadCredentialsException e) {
            int failCount = (user.getLoginFailCount() == null ? 0 : user.getLoginFailCount()) + 1;
            int remainingAttempts = Constants.MAX_LOGIN_FAIL_COUNT - failCount;

            if (failCount >= Constants.MAX_LOGIN_FAIL_COUNT) {
                userMapper.updateLoginFailInfo(user.getId(), failCount, LocalDateTime.now());
                redisUtils.set(lockKey, failCount, Constants.LOCK_TIME_MINUTES, TimeUnit.MINUTES);
                throw new RuntimeException("密码错误次数过多，账号已锁定" + Constants.LOCK_TIME_MINUTES + "分钟");
            } else {
                userMapper.updateLoginFailInfo(user.getId(), failCount, null);
                throw new RuntimeException("用户名或密码错误，还剩" + remainingAttempts + "次机会");
            }
        }
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        try {
            checkUserExists(registerDTO.getPhone(), registerDTO.getEmail());

            User user = new User();
            BeanUtils.copyProperties(registerDTO, user);
            user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
            user.setRole("ROLE_USER");
            user.setStatus(1);

            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            if (e.getMessage().contains("uk_phone")) {
                throw new BusinessException("该手机号已被注册");
            } else if (e.getMessage().contains("uk_email")) {
                throw new BusinessException("该邮箱已被注册");
            } else {
                throw new BusinessException("注册失败，请稍后重试");
            }
        }
    }

    @Override
    public void logout(Long userId) {
        redisUtils.delete(Constants.REDIS_TOKEN_PREFIX + userId);
        SecurityContextHolder.clearContext();
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return convertToVO(user);
    }

    @Override
    @Transactional
    public void updateUserInfo(Long userId, UserUpdateDTO updateDTO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (StringUtils.hasText(updateDTO.getNickname())) {
            user.setNickname(updateDTO.getNickname());
        }
        if (StringUtils.hasText(updateDTO.getEmail())) {
            user.setEmail(updateDTO.getEmail());
        }
        if (StringUtils.hasText(updateDTO.getPhone())) {
            user.setPhone(updateDTO.getPhone());
        }
        if (StringUtils.hasText(updateDTO.getAvatar())) {
            user.setAvatar(updateDTO.getAvatar());
        }

        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void updatePassword(Long userId, PasswordDTO passwordDTO) {
        if (!passwordDTO.getNewPassword().equals(passwordDTO.getConfirmPassword())) {
            throw new RuntimeException("两次输入的新密码不一致");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (!passwordEncoder.matches(passwordDTO.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(passwordDTO.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public PageResult<UserVO> getUserList(UserQueryDTO queryDTO) {
        Page<User> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(User::getUsername, queryDTO.getKeyword())
                    .or()
                    .like(User::getNickname, queryDTO.getKeyword()));
        }

        if (queryDTO.getStatus() != null) {
            wrapper.eq(User::getStatus, queryDTO.getStatus());
        }

        wrapper.orderByDesc(User::getCreateTime);
        Page<User> userPage = userMapper.selectPage(page, wrapper);

        List<UserVO> voList = userPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(userPage.getTotal(), (long) queryDTO.getPageNum(), (long) queryDTO.getPageSize(), voList);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        userMapper.deleteById(userId);
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    private void checkUserExists(String phone, String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone).or().eq(User::getEmail, email);
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            User existingUser = userMapper.selectOne(wrapper);
            if (existingUser != null) {
                if (existingUser.getPhone().equals(phone)) {
                    throw new BusinessException("该手机号已被注册");
                }
                if (existingUser.getEmail().equals(email)) {
                    throw new BusinessException("该邮箱已被注册");
                }
            }
        }
    }
}


