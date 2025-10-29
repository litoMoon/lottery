package com.example.lotterysystem;

import com.example.lotterysystem.dao.Mapper.UserMapper;
import com.example.lotterysystem.dao.dataobject.Encrypt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class sqlTest {
    @Autowired
    UserMapper userMapper;
    @Test
    void phoneCount(){
        int count = userMapper.countByPhoneNumber(new Encrypt("123456"));
        System.out.println("phoneCount:"+count);

    }

}
