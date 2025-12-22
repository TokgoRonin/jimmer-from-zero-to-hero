package com.tokgoronin.advancedfeatures.fake_foreign_key;

import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.runtime.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("fake-foreign-key")
@Configuration
public class FakeForeignKeyConfig {

    /**
     * When using jimmer-spring-boot-starter, the simplest way to configure is to directly modify application.yaml and add the following configuration:
     * <pre>{@code
     * jimmer:
     *   is-foreign-key-enabled-by-default: true
     * }</pre>
     * Alternatively, it can be configured via Customizer:
     */
    @Bean
    Customizer customizer() {
        return builder -> builder.setForeignKeyEnabledByDefault(false);
    }

    /**
     * When using only jimmer-sql, you can configure it in the following way:
     */
    public JSqlClient sqlClient() {
        return JSqlClient.newBuilder()
                         .setForeignKeyEnabledByDefault(false)
                         .build();
    }

}
