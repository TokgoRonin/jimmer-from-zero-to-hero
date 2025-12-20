package com.tokgoronin.advancedfeatures.validate_database;

import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.runtime.Customizer;
import org.babyfish.jimmer.sql.runtime.DatabaseValidationMode;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("validate-database")
@Configuration
public class ValidateDatabaseConfig {

    // When using jimmer-spring-boot-starter, you can use either of the following two ways:
    // Method 1: Configure 'database-validation-mode' in application.yaml

    // Method 2: Register a Customizer Bean and set DatabaseValidationMode in its internal builder
    @Bean
    Customizer customizer() {
        return builder -> builder.setDatabaseValidationMode(DatabaseValidationMode.ERROR);
    }

    // When using only jimmer-sql, you can configure it in the following way:
    public JSqlClient sqlClient() {
        return JSqlClient
                .newBuilder()
                // Note: Other configurations are omitted here, just to demonstrate how to register DatabaseValidationMode with SqlClient
                .setDatabaseValidationMode(DatabaseValidationMode.ERROR)
                .build();
    }
}
