package com.tokgoronin.advancedfeatures.validate_database;

import com.tokgoronin.advancedfeatures.entity.Author;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("validate-database")
@Component
public class ValidateDatabaseRunner implements ApplicationRunner {

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) {
        // In the previous lesson, we manually verified the naming strategy by executing arbitrary queries and observing the SQL logs.
        // This approach has significant drawbacks:
        // 1. It requires writing a large number of queries.
        // 2. It necessitates manual inspection of SQL logs.
        // 3. Even if the table names derived from the naming strategy do not match the actual database table names,
        //    exceptions are only triggered at runtime when the relevant code is executed.

        // Therefore, Jimmer provides a feature to automatically validate the consistency between entity modeling and database schema.
        // When using jimmer-spring-boot-starter, if database validation is configured in any way,
        // Jimmer will automatically perform validation during application startup.
        // However, there is a prerequisite: at least one functionality of SqlClient must be used somewhere in the project.
        // For example:
        sqlClient.findById(Author.class, 1);

        // For cases where jimmer-spring-boot-starter is not used and only jimmer-sql is employed,
        // the following API must be called manually:
        // sqlClient.validateDatabase();

        // The database validation feature verifies not only name correspondence but also other aspects.
        // For details, please refer to the official documentation: https://babyfish-ct.github.io/jimmer-doc/docs/configuration/database-validation
    }

}
