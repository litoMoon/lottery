package com.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
public class UserRegisterParam implements Serializable {

    @NotBlank(message = "用户名信息不能为空")
    private String name;
    @NotBlank(message = "邮箱信息不能为空")
    private String email;
    @NotBlank(message = "电话号码信息不能为空")
    private String phoneNumber;
    private String password;
    @NotBlank(message = "用户身份信息不能为空")
    private String identity;
}
