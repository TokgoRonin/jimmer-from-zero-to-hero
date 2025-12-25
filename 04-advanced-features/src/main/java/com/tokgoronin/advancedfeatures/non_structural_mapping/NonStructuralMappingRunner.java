package com.tokgoronin.advancedfeatures.non_structural_mapping;

import com.tokgoronin.advancedfeatures.entity.*;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.mutation.SaveMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("non-structural-mapping")
@Component
public class NonStructuralMappingRunner implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(NonStructuralMappingRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        BookFetcher fetcher = BookFetcher.$.allScalarFields().authors(AuthorFetcher.$.allScalarFields());
        // Note the JOIN statement in the SQL when loading authors; it uses the text defined in @JoinSql.
        Book book = sqlClient.findById(fetcher, 1);
        LOGGER.info("book: {}", book);

        // Pitfall: non-structural mapping can not be saved
        Book testBook = BookDraft.$.produce(draft -> draft
                .setName("save with non structural mapping")
                .setEdition(1)
                .setPrice(100.0)
                .setTenant("a")
                .setBookStoreId(2)
                // Non-structural mapping cannot be saved because it can contain arbitrary logic, making it difficult to create a simple, unified abstraction.
                // Additionally, non-structural mapping has always been used by a relatively small number of people (and should not be used anymore except for compatibility with old projects).
                // Its priority is very low, so there has not been enough time and effort to address this issue yet.
                .addIntoAuthors(author -> author.setId(3))
                .addIntoAuthors(author -> author.setId(4))
        );
        // This save will raise a SaveException$UnstructuredAssociation
        sqlClient.saveCommand(testBook).setMode(SaveMode.INSERT_ONLY).execute();
    }

}
