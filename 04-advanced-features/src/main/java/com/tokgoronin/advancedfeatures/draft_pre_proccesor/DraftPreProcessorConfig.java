package com.tokgoronin.advancedfeatures.draft_pre_proccesor;

import org.babyfish.jimmer.sql.JSqlClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("draft-pre-processor")
@Configuration
public class DraftPreProcessorConfig {

    /**
     * When using jimmer-spring-boot-starter, you can simply register a bean of the corresponding type into the Spring container.
     * <p>
     * For example:
     * </p>
     */
    @Bean
    BaseTimeDraftPreProcessor baseTimeDraftPreProcessor() {
        return new BaseTimeDraftPreProcessor();
    }

    /**
     * When using only jimmer-sql, you can configure it in the following way:
     */
    public JSqlClient sqlClient() {
        return JSqlClient
                .newBuilder()
                // Note: Other configurations are omitted here, just to demonstrate how to register DraftPreProcessor with SqlClient
                .addDraftPreProcessor(new BaseTimeDraftPreProcessor())
                .build();
    }
}
