package com.tokgoronin.advancedfeatures.jsonconverter;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;

// @Profile("json-converter")
// @Configuration
public class JacksonObjectMapperConfig {

    // Use this global configuration to automatically convert Long types to String,
    // eliminating the need to add @JsonSerialize to every property that requires conversion.
    // @Bean
    Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> builder.serializerByType(Long.class, ToStringSerializer.instance);
    }
}
