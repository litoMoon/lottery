package com.example.lotterysystem;

import com.example.lotterysystem.common.utils.MailUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class MailTest {
    @Autowired
    MailUtil mailUtil;
    @Test
    public void mailTest(){
        mailUtil.sendSampleMail("3509324337@qq.com","我是标题","我是正文");
    }
}
