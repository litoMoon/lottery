package com.example.lotterysystem.controller;

import com.example.lotterysystem.common.pojo.CommonResult;
import com.example.lotterysystem.common.utils.ConvertUtil;
import com.example.lotterysystem.common.utils.JacksonUtil;
import com.example.lotterysystem.controller.param.UserMessageLoginParam;
import com.example.lotterysystem.controller.param.UserPasswordLoginParam;
import com.example.lotterysystem.controller.param.UserRegisterParam;
import com.example.lotterysystem.controller.result.UserListResult;
import com.example.lotterysystem.controller.result.UserLoginResult;
import com.example.lotterysystem.controller.result.UserRegisterResult;
import com.example.lotterysystem.service.UserService;
import com.example.lotterysystem.service.VerificationCodeService;
import com.example.lotterysystem.service.dto.UserListDTO;
import com.example.lotterysystem.service.dto.UserLoginDTO;
import com.example.lotterysystem.service.dto.UserRegisterDTO;
import com.example.lotterysystem.service.enums.UserIdentityEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class UserController {
    @Autowired
    UserService userService;
    @Autowired
    VerificationCodeService verificationCodeService;

    /**
     * 用户注册
     *
     * @param param
     * @return
     */
    @PostMapping("/register")
    public CommonResult<UserRegisterResult> userRegister(@Validated @RequestBody UserRegisterParam param) {
        //日志打印--有助于日后的排查错误信息
        log.info("用户注册信息：{}", JacksonUtil.writeValueAsString(param));//返回的为jason字符串
        UserRegisterDTO userRegisterDTO = userService.userRegister(param);
        //需要把从 service 返回的数据转为 controller 层返回的数据
        return CommonResult.success(ConvertUtil.convertToUserRegisterResult(userRegisterDTO));
    }

    /**
     * 发送验证码
     * @param phoneNumber 手机号
     * @return 统一返回
     */
    @RequestMapping("/verification-code/send")
    public CommonResult<Boolean> sendVerificationCode(String phoneNumber) {
        log.info("sendVerificationCode phoneNumber:{}", phoneNumber);//打印参数
        verificationCodeService.sendVerificationCode(phoneNumber);//中间如果出异常会抛出
        return CommonResult.success(Boolean.TRUE);//走到这里就成功了
    }

    /**
     * 用户使用密码进行登录
     * @param param 登录参数
     * @return 统一结果返回
     */
    @RequestMapping("/password/login")
    public CommonResult<UserLoginResult> userPasswordLogin(@Validated @RequestBody UserPasswordLoginParam param) {
        UserLoginDTO userLoginDTO = userService.userPasswordLogin(param);
        return CommonResult.success(ConvertUtil.convertToUserLoginResult(userLoginDTO));
    }

    @RequestMapping("/message/login")
    public CommonResult<UserLoginResult> userMessageLogin(@Validated @RequestBody UserMessageLoginParam param) {
        UserLoginDTO userLoginDTO = userService.userMessageLogin(param);
        return CommonResult.success(ConvertUtil.convertToUserLoginResult(userLoginDTO));
    }

    @RequestMapping("/base-user/find-list")
    public CommonResult<List<UserListResult>> getUserList(String identity) {
        log.info("getUserList identity:{}", identity);
        //这里将参数与枚举类型挂钩
        List<UserListDTO> users = userService.getUserList(UserIdentityEnum.forName(identity));
        return CommonResult.success(ConvertUtil.convertToListUserListResult(users));
    }

}
