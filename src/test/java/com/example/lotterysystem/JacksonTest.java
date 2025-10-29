package com.example.lotterysystem;

import com.example.lotterysystem.common.utils.JacksonUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.Serializable;

@SpringBootTest
public class JacksonTest {
    class People implements Serializable {
        public String name="zhangsan";
        public int age=18;
        public String sex="M";
    }
    People people=new People();
    @Test
    public void changeTest(){
        System.out.println(JacksonUtil.writeValueAsString(people));
    }

}

