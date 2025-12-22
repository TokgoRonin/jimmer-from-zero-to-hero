package com.tokgoronin.advancedfeatures.draft_interceptor;

import org.babyfish.jimmer.sql.JSqlClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("draft-interceptor")
@Configuration
public class DraftInterceptorConfig {

    // @Bean
    TreeNodeDraftInterceptor treeNodeDraftInterceptor() {
        return new TreeNodeDraftInterceptor();
    }

    /**
     * When using jimmer-spring-boot-starter, you can simply register a bean of the corresponding type into the Spring container.
     * <p>
     * For example:
     * </p>
     */
    @Bean
    BaseTimeDraftInterceptor baseTimeDraftInterceptor() {
        return new BaseTimeDraftInterceptor();
    }

    /**
     * When using only jimmer-sql, you can configure it in the following way:
     */
    public JSqlClient sqlClient() {
        return JSqlClient
                .newBuilder()
                // Note: Other configurations are omitted here, just to demonstrate how to register DraftInterceptor with SqlClient
                .addDraftInterceptor(new BaseTimeDraftInterceptor())
                .build();
    }
}
