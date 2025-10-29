package com.example.lotterysystem.common.utils;

import cn.hutool.captcha.LineCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;


public class CaptchaUtil {
    public static String getCaptcha(int length) {
        RandomGenerator randomGenerator = new RandomGenerator("0123456789", length);//表示生成长度为 length 的数字验证码
        LineCaptcha lineCaptcha = cn.hutool.captcha.CaptchaUtil.createLineCaptcha(200, 100);
        lineCaptcha.setGenerator(randomGenerator);
        // 重新⽣成code
        lineCaptcha.createCode();
        return lineCaptcha.getCode();
    }
}
