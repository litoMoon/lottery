package com.example.lotterysystem.service.impl;

import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.common.utils.CaptchaUtil;
import com.example.lotterysystem.common.utils.RedisUtil;
import com.example.lotterysystem.common.utils.RegexUtil;
import com.example.lotterysystem.service.VerificationCodeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VerificationCodeServiceImpl implements VerificationCodeService {

    //对于 Redis 里面的 key 需要标准化：为了区分业务，应该给 key 定义前缀：
    private static final String VERIFICATION_CODE_PREFIX = "VERIFICATION_CODE_PREFIX_";
    private static final Long VERIFICATION_CODE_TIMEOUT = 60L;//60秒
    @Autowired
    RedisUtil redisUtil;

    @Override
    public void sendVerificationCode(String phoneNumber) {
        //校验手机号
        if (!RegexUtil.checkMobile(phoneNumber)) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }
        //生成验证码
        String code = CaptchaUtil.getCaptcha(4);//生成了验证码
        log.info("VerificationCodeServiceImpl sendVerificationCode:{}", code);

        //缓存验证码
        redisUtil.set(VERIFICATION_CODE_PREFIX + phoneNumber, code, VERIFICATION_CODE_TIMEOUT);//将验证码存入redis

    }

    @Override
    public String getVerificationCode(String phoneNumber) {
        //校验手机号
        if (!RegexUtil.checkMobile(phoneNumber)) {
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }
        //获取验证码
        return redisUtil.get(VERIFICATION_CODE_PREFIX + phoneNumber);
    }
}
