package com.tokgoronin.advancedfeatures.filter;

import org.babyfish.jimmer.sql.JSqlClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("tenant-filter")
@Configuration
public class TenantFilterConfig {

    /**
     * When using jimmer-spring-boot-starter, you can simply register a bean of the corresponding type into the Spring container.
     * <p>
     * For example:
     * </p>
     */
    @Bean
    TenantFilter tenantFilter() {
        return new TenantFilter();
    }

    /**
     * When using only jimmer-sql, you can configure it in the following way:
     */
    public JSqlClient sqlClient() {
        return JSqlClient
                .newBuilder()
                // Note: Other configurations are omitted here, just to demonstrate how to register Filter with SqlClient
                .addFilters(new TenantFilter())
                .build();
    }

}
