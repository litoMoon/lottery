package com.example.lotterysystem.common.utils;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.json.JsonParseException;
import org.springframework.stereotype.Component;


import java.io.Serializable;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * tryparse是提供给 Jackson序列化/反序列化的语法糖
 */

@Component
//用来进行序列化
public class JacksonUtil {
    private JacksonUtil() {
        //空构造方法
    }

    //创建了单例的  OBJECT_MAPPER
    private static final ObjectMapper OBJECT_MAPPER;

    static {
        OBJECT_MAPPER = new ObjectMapper();
    }

    private static ObjectMapper getObjectMapper() {

        return OBJECT_MAPPER;
    }

    //对下面的方法在进行一层封装
    private static <T> T tryParse(Callable<T> parser) {
        return tryParse(parser, JacksonException.class);
    }

    //参数值第一个是 lambda 表达式，第二个是异常的定义
    private static <T> T tryParse(Callable<T> parser, Class<? extends Exception> check) {
        try {
            return parser.call();//在这里会执行lambda表达式，在执行过程中有异常出现就会进行catch
            //以writeValueAsString方法为例，这里执行的是getObjectMapper().writeValueAsString(object)这里
        } catch (Exception ex) {
            if (check.isAssignableFrom(ex.getClass())) {
                throw new JsonParseException(ex);
            }
            throw new IllegalStateException(ex);
        }
    }

    //序列化--json是序列化为文本格式
    public static String writeValueAsString(Object object) {
        return JacksonUtil.tryParse(() ->
                JacksonUtil.getObjectMapper().writeValueAsString(object)
        );
    }

    //反序列化
    public static <T> T readeValue(String content, Class<T> valueType) {
        return JacksonUtil.tryParse(() ->
                JacksonUtil.getObjectMapper().readValue(content, valueType)
        );
    }

    //List反序列化
    public static <T> T readeListValue(String content, Class<?> valueType) {
        JavaType javaType = JacksonUtil.getObjectMapper().getTypeFactory()
                .constructParametricType(List.class, valueType);
        return JacksonUtil.tryParse(() ->
                JacksonUtil.getObjectMapper().readValue(content, javaType)
        );
    }


}
