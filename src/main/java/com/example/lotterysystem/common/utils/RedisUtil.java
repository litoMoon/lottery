package com.example.lotterysystem.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

@Slf4j
@Configuration
public class RedisUtil {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public boolean set(String key, String value) {
        try {
            stringRedisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            log.error("RedisUtil error,set({},{})", key, value, e);
            return false;
        }

    }

    public boolean set(String key, String value, Long time) {
        try {
            stringRedisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
            return true;
        } catch (Exception e) {
            log.error("RedisUtil error,set({},{})", key, value, e);
            return false;
        }

    }

    public String get(String key) {
        try {
            return stringRedisTemplate.opsForValue().get(key);

        } catch (Exception e) {
            log.error("RedisUtil error,get({})", key, e);
            return null;
        }

    }

    public boolean del(String... key) {
        try {
            if (key != null && key.length > 0) {
                if (key.length == 1) stringRedisTemplate.delete(key[0]);
                else stringRedisTemplate.delete(
                        (Collection<String>) CollectionUtils.arrayToList(key)
                );
            }
            return true;
        } catch (Exception e) {
            log.error("RedisUtil error,del({})", key, e);
            return false;
        }

    }

    public boolean hasKey(String key) {
        try {
            //首先是判断key有没有值，然后判读那 redis 数据库中是否有 key 的值存在
            return StringUtils.hasText(key) ? stringRedisTemplate.hasKey(key) : false;
        } catch (Exception e) {
            log.error("RedisUtil error,hasKey({})", key);
            return false;
        }

    }


}
