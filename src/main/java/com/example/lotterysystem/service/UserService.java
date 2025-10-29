package com.example.lotterysystem.service;

import com.example.lotterysystem.controller.param.UserMessageLoginParam;
import com.example.lotterysystem.controller.param.UserPasswordLoginParam;
import com.example.lotterysystem.controller.param.UserRegisterParam;
import com.example.lotterysystem.service.dto.UserListDTO;
import com.example.lotterysystem.service.dto.UserLoginDTO;
import com.example.lotterysystem.service.dto.UserRegisterDTO;
import com.example.lotterysystem.service.enums.UserIdentityEnum;

import java.util.List;

public interface UserService {
    UserRegisterDTO userRegister(UserRegisterParam param);

    UserLoginDTO userPasswordLogin(UserPasswordLoginParam param);

    UserLoginDTO userMessageLogin(UserMessageLoginParam param);

    /**
     * 根据身份信息查询人员列表
     *
     * @param identity
     * @return
     */
    List<UserListDTO> getUserList(UserIdentityEnum identity);
}
