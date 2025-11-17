package com.easyfarm.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.text.SimpleDateFormat;
import java.util.TimeZone;

@Configuration
public class RedisConfig {

    @Autowired
    private RedisConnectionFactory factory;

    @Bean
    public RedisTemplate<String, Object> redisTemplate() {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(factory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());

        // 创建并配置ObjectMapper
        ObjectMapper om = createObjectMapper();

        // 通过构造函数设置ObjectMapper
        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(om, Object.class);
        redisTemplate.setValueSerializer(serializer);

        return redisTemplate;
    }

    /**
     * 创建并配置ObjectMapper
     * 提取为独立方法便于复用和维护
     */
    private ObjectMapper createObjectMapper() {
        ObjectMapper om = new ObjectMapper();
        // 注册JavaTimeModule，支持Java 8日期时间API
        om.registerModule(new JavaTimeModule());
        // 设置所有字段（包括私有字段）都可见
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 设置日期格式
        om.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        // 设置时区为系统默认时区
        om.setTimeZone(TimeZone.getDefault());
        // 禁用注解检查，提高性能
        om.configure(MapperFeature.USE_ANNOTATIONS, false);
        // 反序列化时忽略未知属性，避免解析失败
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 序列化时忽略空Bean，避免空对象序列化失败
        om.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        // 启用默认类型信息，用于多态类型处理
        om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        // 序列化时忽略null值，减少存储空间
        om.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        return om;
    }
}