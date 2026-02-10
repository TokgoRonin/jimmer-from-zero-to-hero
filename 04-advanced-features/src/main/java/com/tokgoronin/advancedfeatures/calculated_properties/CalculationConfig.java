package com.tokgoronin.advancedfeatures.calculated_properties;

import org.babyfish.jimmer.spring.cfg.support.SpringTransientResolverProvider;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.di.DefaultTransientResolverProvider;
import org.babyfish.jimmer.sql.runtime.Customizer;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("complex-calculation")
@Component
public class CalculationConfig {

    // When using jimmer-spring-boot-starter, you can configure it as follows:
    @Bean
    Customizer customizer(ApplicationContext ctx) {
        return builder -> {
            // Note that jimmer-spring-boot-starter uses SpringTransientResolverProvider by default.
            builder.setTransientResolverProvider(new SpringTransientResolverProvider(ctx));
        };
    }

    // When using only jimmer-sql, you can configure it as follows:
    public JSqlClient sqlClient() {
        // The Builder of JSqlClient uses DefaultTransientResolverProvider by default.
        return JSqlClient
                .newBuilder()
                .setTransientResolverProvider(DefaultTransientResolverProvider.INSTANCE)
                .build();
    }
}
