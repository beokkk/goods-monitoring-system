package com.inventory.system.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private String tokenType;
    private Long expiresIn;
    private UserVO userInfo;
}
