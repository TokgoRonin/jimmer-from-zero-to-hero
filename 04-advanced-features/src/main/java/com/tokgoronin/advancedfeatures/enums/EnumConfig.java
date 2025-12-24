package com.tokgoronin.advancedfeatures.enums;

import org.babyfish.jimmer.sql.EnumType;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.runtime.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("enums")
@Configuration
public class EnumConfig {

    /**
     * When using jimmer-spring-boot-starter, the simplest way to configure is to directly modify application.yaml and add the following configuration:
     * <pre>{@code
     * jimmer:
     *   default-enum-strategy: name
     * }</pre>
     * Alternatively, it can be configured via Customizer:
     */
    @Bean
    Customizer customizer() {
        return builder -> builder.setDefaultEnumStrategy(EnumType.Strategy.NAME);
    }

    /**
     * When using only jimmer-sql, you can configure it in the following way:
     */
    public JSqlClient sqlClient() {
        return JSqlClient
                .newBuilder()
                // Note that other configurations are omitted here, just to demonstrate how to register DefaultEnumStrategy with SqlClient
                .setDefaultEnumStrategy(EnumType.Strategy.NAME)
                .build();
    }
}
