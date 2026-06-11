package com.inventory.system.security;

import com.inventory.system.entity.User;
import com.inventory.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String loginName) throws UsernameNotFoundException {
        User user = null;

        if (loginName.matches("^1[3-9]\\d{9}$")) {
            user = userMapper.selectByPhone(loginName);
            if (user != null) {
                log.info("通过手机号找到用户: {}", loginName);
            }
        }

        if (user == null) {
            user = userMapper.selectByUsername(loginName);
            if (user != null) {
                log.info("通过用户名找到用户: {}", loginName);
            }
        }

        if (user == null) {
            log.error("用户不存在: {}", loginName);
            throw new UsernameNotFoundException("用户不存在");
        }

        return UserDetailsImpl.build(user);
    }

}
