package com.example.lotterysystem;

import com.example.lotterysystem.common.pojo.CommonResult;
import com.example.lotterysystem.common.utils.JacksonUtil;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//序列化反序列化测试工具类的书写
@SpringBootTest
public class JacksonUtilTest {
    ObjectMapper objectMapper=new ObjectMapper();
    @Test
    public void jacksonTest(){
//        CommonResult<String> result = CommonResult.fail(500, "系统出错");//新创建了一个对象
//        String str=null;
//        //将创建的对象序列化
//        try {
//            str = objectMapper.writeValueAsString(result);
//            System.out.println(str);
//        } catch (JsonProcessingException e) {
//            e.printStackTrace();
//        }
//
//        CommonResult commonResult;
//        //反序列化
//        try {
//           commonResult = objectMapper.readValue(str, CommonResult.class);
//            System.out.println(commonResult.getMsg());
//        } catch (JsonProcessingException e) {
////            e.printStackTrace();
////        }
//
//        //序列化List
//        List<CommonResult<String>> s=new ArrayList<>(
//                Arrays.asList(CommonResult.success("成功1"),CommonResult.success("成功2")));
//                String str1=null;
//        try {
//            str1 = objectMapper.writeValueAsString(s);
//            System.out.println(str1);
//        } catch (JsonProcessingException e) {
//            e.printStackTrace();
//        }
//
//        //反序列化
//        JavaType javaType= objectMapper.getTypeFactory()
//                .constructParametricType(List.class,CommonResult.class);
//
//        try {
//            s = objectMapper.readValue(str1, javaType);
//            for (CommonResult<String> result1:s) {
//                System.out.println(result1.getData());
//            }
//        } catch (JsonProcessingException e) {
//            e.printStackTrace();
//        }


    }
    @Test
    public void testMyJacksonUtil(){
        CommonResult<String> r = CommonResult.success("普通对象的序列化");
        String s;
        //普通对象的序列化
        s = JacksonUtil.writeValueAsString(r);
        System.out.println(s);

        //普通对象的反序列化
        CommonResult commonResult = JacksonUtil.readeValue(s, CommonResult.class);
        System.out.println(commonResult.getData());


        List<CommonResult<String>> r2 = new ArrayList<>(
                Arrays.asList(CommonResult.success("List成功1"),CommonResult.success("List成功2")));
        String s2;
        //List的序列化
        s2 = JacksonUtil.writeValueAsString(r2);
        System.out.println(s2);

        //普通对象的反序列化
        r2=JacksonUtil.readeListValue(s2, CommonResult.class);
        for (CommonResult<String> result1:r2) {
            System.out.println(result1.getData());
        }


    }
}
