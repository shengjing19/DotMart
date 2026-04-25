/**
 * Jackson配置
 * 配置会让整个项目的所有接口，在返回 JSON 时，
 * 自动将所有 null 的字符串字段转为 ""（空字符串）
 * by shengjing19(Hisx12123)
 * 2026/2/15
 * */
package com.echo.dotmart.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer customizer() {
        return builder -> {
            // 覆盖 String 类型的序列化行为
            builder.serializerByType(String.class, new JsonSerializer<String>() {
                @Override
                public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                    if (value == null) {
                        // 如果是 null，写入空字符串 ""
                        gen.writeString("");
                    } else {
                        // 如果不是 null，正常写入原值
                        gen.writeString(value);
                    }
                }
            });
        };
    }
}