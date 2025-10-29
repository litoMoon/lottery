package com.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;


import java.io.Serializable;


@Data
@EqualsAndHashCode(callSuper = true)
public class UserMessageLoginParam extends LoginBaseParam{
    @NotBlank(message = "电话号码不能为空")
    private String loginMobile;//这里是电话号码＋验证码进行的登录操作
    @NotBlank(message = "验证码信息不能为空")
    private String verificationCode;

}
