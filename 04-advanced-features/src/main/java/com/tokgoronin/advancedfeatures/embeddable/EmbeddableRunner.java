package com.tokgoronin.advancedfeatures.embeddable;

import com.tokgoronin.advancedfeatures.entity.Author;
import com.tokgoronin.advancedfeatures.entity.AuthorDraft;
import com.tokgoronin.advancedfeatures.entity.AuthorFetcher;
import com.tokgoronin.advancedfeatures.entity.FullNameFetcher;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("embeddable")
@Component
public class EmbeddableRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmbeddableRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        LOGGER.info("query id and fullName ================>");
        // Since an embeddable property is treated as a whole property, when used in a fetcher, it includes all properties defined within it.
        AuthorFetcher fetcher1 = AuthorFetcher.$.fullName();
        Author author1 = sqlClient.findById(fetcher1, 1);
        LOGGER.info("author1: {}", author1);

        LOGGER.info("query id and fullName's firstName ================>");
        // Embeddable properties also generate Fetchers, allowing for deep fetching of their internal properties.
        AuthorFetcher fetcher2 = AuthorFetcher.$.fullName(FullNameFetcher.$.firstName());
        Author author2 = sqlClient.findById(fetcher2, 1);
        LOGGER.info("author2: {}", author2);

        LOGGER.info("query allScalarFields ================>");
        AuthorFetcher fetcher3 = AuthorFetcher.$.allScalarFields();
        Author author3 = sqlClient.findById(fetcher3, 1);
        LOGGER.info("author3: {}", author3);

        LOGGER.info("query allScalarFields and fullName ================>");
        // Even though both allScalarFields and fullName contain first_name and last_name,
        // the generated SQL will only query first_name and last_name once, avoiding duplicate columns in the SELECT clause.
        AuthorFetcher fetcher4 = AuthorFetcher.$.allScalarFields().fullName();
        Author author4 = sqlClient.findById(fetcher4, 1);
        LOGGER.info("author4: {}", author4);

        LOGGER.info("save author with fullName ================>");
        Author author = AuthorDraft.$.produce(draft -> draft
                .applyFullName(it -> it
                        .setFirstName("John")
                        .setLastName("Procello")
                )
                .setGender("M")
        );
        sqlClient.saveCommand(author).execute();
    }
}
