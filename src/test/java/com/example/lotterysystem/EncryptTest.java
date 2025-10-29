package com.example.lotterysystem;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.symmetric.AES;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;


@SpringBootTest
public class EncryptTest {

        // sha256加密、属于 hash 加密
        @Test
        void sha256Test() {
            // 这里hash算法是固定的，那么算出来的值也是固定的
            String encrypt = DigestUtil.sha256Hex("123456789");
            System.out.println("经过 sha256 哈希后的内容：" + encrypt);
            //15e2b0d3c33891ebb0f1ef609ec419420c20e320ce94c65fbc8c3312448eb225

        }

        //aes是对称加密
       @Test
        void aesTest(){
            byte[] KEYS="123456789abcdefg".getBytes(StandardCharsets.UTF_8);//生成密钥

           //加密
           AES aes= SecureUtil.aes(KEYS);
           String encrypt=aes.encryptHex("12345678");
           System.out.println("经过aes加密后的内容："+encrypt);
           //经过aes加密后的内容：4efb957144eba85c44a016b545e12dd6

           //解密
           System.out.println("经过 aes 解密后的内容："+SecureUtil.aes(KEYS).decryptStr(encrypt));
           // 12345678


       }

}
