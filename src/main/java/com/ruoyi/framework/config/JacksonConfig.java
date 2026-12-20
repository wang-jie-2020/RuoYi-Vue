package com.ruoyi.framework.config;

import java.io.IOException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 雪花ID超出 JS Number.MAX_SAFE_INTEGER（2^53-1）时会丢精度，
 * 超过该范围的 Long 序列化为字符串，历史短ID保持数字不影响前端比较逻辑。
 */
@Configuration
public class JacksonConfig
{
    private static final long MAX_SAFE = 9007199254740991L;

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer longToStringCustomizer()
    {
        SafeLongSerializer serializer = new SafeLongSerializer();
        return builder -> builder
                .serializerByType(Long.class, serializer)
                .serializerByType(Long.TYPE, serializer);
    }

    static class SafeLongSerializer extends JsonSerializer<Long>
    {
        @Override
        public void serialize(Long value, JsonGenerator gen, SerializerProvider provider) throws IOException
        {
            if (value == null)
            {
                gen.writeNull();
            }
            else if (value > MAX_SAFE || value < -MAX_SAFE)
            {
                gen.writeString(value.toString());
            }
            else
            {
                gen.writeNumber(value);
            }
        }
    }
}
