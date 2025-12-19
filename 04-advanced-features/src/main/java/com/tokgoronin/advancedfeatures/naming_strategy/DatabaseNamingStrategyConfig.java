package com.tokgoronin.advancedfeatures.naming_strategy;

import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.meta.DatabaseNamingStrategy;
import org.babyfish.jimmer.sql.runtime.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("database-naming-strategy")
@Configuration
public class DatabaseNamingStrategyConfig {

    // Method 1: Register a DatabaseNamingStrategy Bean.
    @Bean
    DatabaseNamingStrategy databaseNamingStrategy() {
        return new PrefixedDatabaseNamingStrategy(true);
    }

    // Method 2: Register a Customizer Bean and set the DatabaseNamingStrategy in the Customizer builder.
    // @Bean
    Customizer customizer() {
        return builder -> {
            builder.setDatabaseNamingStrategy(new PrefixedDatabaseNamingStrategy(true));
        };
    }

    // If only the jimmer-sql package is used, you can also set it up like this:
    public JSqlClient sqlClient() {
        return JSqlClient
                .newBuilder()
                // Note: Other configurations are omitted here, just to demonstrate how to register DatabaseNamingStrategy with SqlClient
                .setDatabaseNamingStrategy(new PrefixedDatabaseNamingStrategy(true))
                .build();
    }
}
