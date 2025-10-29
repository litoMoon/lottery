package com.example.lotterysystem.service.impl;


import cn.hutool.crypto.digest.DigestUtil;
import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.common.utils.ConvertUtil;
import com.example.lotterysystem.common.utils.JWTUtil;
import com.example.lotterysystem.common.utils.RedisUtil;
import com.example.lotterysystem.common.utils.RegexUtil;
import com.example.lotterysystem.controller.param.UserMessageLoginParam;
import com.example.lotterysystem.controller.param.UserPasswordLoginParam;
import com.example.lotterysystem.controller.param.UserRegisterParam;
import com.example.lotterysystem.dao.Mapper.UserMapper;
import com.example.lotterysystem.dao.dataobject.Encrypt;
import com.example.lotterysystem.dao.dataobject.UserDO;
import com.example.lotterysystem.service.UserService;
import com.example.lotterysystem.service.VerificationCodeService;
import com.example.lotterysystem.service.dto.UserListDTO;
import com.example.lotterysystem.service.dto.UserLoginDTO;
import com.example.lotterysystem.service.dto.UserRegisterDTO;
import com.example.lotterysystem.service.enums.UserIdentityEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;

@Service
public class UserRegisterImpl implements UserService {
    @Autowired
    UserMapper userMapper;
    @Autowired
    RedisUtil redisUtil;
    @Autowired
    VerificationCodeService verificationCodeService;

    @Override
    public UserRegisterDTO userRegister(UserRegisterParam param) {
        //校验注册信息
        checkRegisterInfo(param);

        //加密私密数据（构造dao层的请求）--存储，查询这些
        UserDO userDO = ConvertUtil.convertToUserDO(param);
        //保存数据
        userMapper.insert(userDO);
        //构造返回
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setUserId(userDO.getId());
        return userRegisterDTO;
    }

    /**
     * 密码进行登录
     *
     * @param param
     * @return
     */

    @Override
    public UserLoginDTO userPasswordLogin(UserPasswordLoginParam param) {
        UserDO userDO = new UserDO();
        if (RegexUtil.checkMobile(param.getLoginName())) {
            //这里知道是根据手机号进行登录的
            userDO = userMapper.selectByMobile(new Encrypt(param.getLoginName()));

        } else if (RegexUtil.checkMail(param.getLoginName())) {
            //这里知道是根据邮箱信息进行登录的
            userDO = userMapper.selectByMail(param.getLoginName());

        } else {
            throw new ServiceException(ServiceErrorCodeConstants.LOGIN_INFO_ERROR);
        }
        if (userDO == null) {
            throw new ServiceException(ServiceErrorCodeConstants.USER_INFO_IS_EMPTY);
        } else {
            if (StringUtils.hasText(param.getIdentity())
                    && !param.getIdentity()
                    .equalsIgnoreCase(userDO.getIdentity().name())) {
                throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
            }
            if (!DigestUtil.sha256Hex(param.getPassword()).equals(userDO.getPassword())) {
                throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_ERROR);
            }
            HashMap<String, Object> map = new HashMap<>();
            map.put("id", userDO.getId());
            map.put("identity", userDO.getIdentity());
            String token = JWTUtil.genJwt(map);//生成token
            return ConvertUtil.convertToUserDTO(token, userDO.getIdentity().name());
        }
    }

    /**
     * 电话号码 + 验证码进行登录
     *
     * @param param
     * @return
     */
    @Override
    public UserLoginDTO userMessageLogin(UserMessageLoginParam param) {
        //格式正确
        if (!RegexUtil.checkMobile(param.getLoginMobile())) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }
        UserDO userDO = userMapper.selectByMobile(new Encrypt(param.getLoginMobile()));
        if (userDO == null) {
            throw new ServiceException(ServiceErrorCodeConstants.USER_INFO_IS_EMPTY);
        } else {
            if (StringUtils.hasText(param.getIdentity())
                    && !param.getIdentity()
                    .equalsIgnoreCase(userDO.getIdentity().name())) {
                throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
            }
            //从 redis 中获取验证码
            String code = verificationCodeService.getVerificationCode(param.getLoginMobile());
            if (!param.getVerificationCode().equals(code)) {
                throw new ServiceException(ServiceErrorCodeConstants.VERIFICATION_ERROR);
            }
            HashMap<String, Object> map = new HashMap<>();
            map.put("id", userDO.getId());
            map.put("identity", userDO.getIdentity());
            String token = JWTUtil.genJwt(map);//生成token
            return ConvertUtil.convertToUserDTO(token, userDO.getIdentity().name());
        }

    }

    @Override
    public List<UserListDTO> getUserList(UserIdentityEnum identityInfo) {
        String identity = identityInfo == null ? null : identityInfo.name();
        List<UserDO> users = userMapper.selectUserListByIdentity(identity);
        return ConvertUtil.convertToUserListDTO(users);
    }

    private void checkRegisterInfo(UserRegisterParam param) {
        if (null == param) {
            throw new ServiceException(ServiceErrorCodeConstants.REGISTER_INFO_EMPTY);
        }

        //校验邮箱格式 xxx@xxx.xx
        if (!RegexUtil.checkMail(param.getEmail())) {
            throw new ServiceException(ServiceErrorCodeConstants.EMAIL_ERROR);
        }
        //校验手机号格式
        if (!RegexUtil.checkMobile(param.getPhoneNumber())) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }
        //校验身份信息
        if (null == UserIdentityEnum.forName(param.getIdentity())) {
            throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }
        //校验管理员密码必填
        if (param.getIdentity().equalsIgnoreCase(UserIdentityEnum.ADMIN.name())) {
            if (!StringUtils.hasLength(param.getPassword())) {
                throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_IS_EMPTY);
            }
        }
        //校验密码，至少6位
        //使用这个方法查看是否有填密码
        if (StringUtils.hasText(param.getPassword()) //表示是管理员
                && !RegexUtil.checkPassword(param.getPassword())) {
            throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_ERROR);
        }
        //校验邮箱唯一，需要查询数据库的信息
        if (checkEmailUsed(param.getEmail())) {
            throw new ServiceException(ServiceErrorCodeConstants.EMAIL_NOT_UNIQUE);
        }
        //校验手机号唯一
        if (checkPhoneNumberUsed(param.getPhoneNumber())) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_NOT_UNIQUE);
        }
    }

    //前端传来的数据是 String 类型
    private boolean checkPhoneNumberUsed(String phoneNumber) {
        if (!StringUtils.hasText(phoneNumber)) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_IS_EMPTY);
        }
        return userMapper.countByPhoneNumber(new Encrypt(phoneNumber)) > 0;
    }

    private boolean checkEmailUsed(String email) {
        if (!StringUtils.hasText(email)) {
            throw new ServiceException(ServiceErrorCodeConstants.EMAIL_IS_EMPTY);
        }
        return userMapper.countByEmail(email) > 0;

    }
}
