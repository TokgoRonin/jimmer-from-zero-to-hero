package com.tokgoronin.advancedfeatures.jsonconverter;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("json-converter")
@Configuration
public class JacksonObjectMapperConfig {

    // Use this global configuration to automatically convert Long types to String,
    // eliminating the need to add @JsonSerialize to every property that requires conversion.
    // @Bean
    Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> builder.serializerByType(long.class, ToStringSerializer.instance);
    }

}
