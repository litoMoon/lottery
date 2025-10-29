package com.example.lotterysystem;

import com.example.lotterysystem.common.utils.RedisUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@SpringBootTest
public class RedisTest {
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    RedisUtil redisUtil;
    @Test
    void redisTest(){
        redisTemplate.opsForValue().set("key2","value2");
        System.out.println(redisTemplate.opsForValue().get("key1"));

    }
    @Test
    void redisTest2(){
        redisUtil.set("key3","value3");
        redisUtil.set("key4","value4",60L);//60秒
        System.out.println(redisUtil.get("key2"));
        redisUtil.del("key2");
        System.out.println(redisUtil.get("key2"));

    }

}
