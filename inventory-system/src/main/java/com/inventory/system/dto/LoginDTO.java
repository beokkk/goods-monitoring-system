package com.inventory.system.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginDTO {

    private String phone;

    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
