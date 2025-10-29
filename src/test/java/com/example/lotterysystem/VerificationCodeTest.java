package com.example.lotterysystem;

import com.example.lotterysystem.service.VerificationCodeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class VerificationCodeTest {
    @Autowired
    VerificationCodeService verificationCodeService;
    @Test
    public void verificationCodeTest(){
        verificationCodeService.sendVerificationCode("18723555441");//生成验证码
    }
    @Test
    public void verificationCodeTest2(){
        System.out.println(verificationCodeService.getVerificationCode("18723555441"));
    }

}
