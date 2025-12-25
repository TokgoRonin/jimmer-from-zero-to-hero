package com.tokgoronin.advancedfeatures.view_properties;

import com.tokgoronin.advancedfeatures.entity.AuthorFetcher;
import com.tokgoronin.advancedfeatures.entity.Book;
import com.tokgoronin.advancedfeatures.entity.BookFetcher;
import com.tokgoronin.advancedfeatures.entity.BookStoreFetcher;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("id-view")
@Component
public class IdViewRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(IdViewRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // In this example, since we need to query all properties of the associated objects, it is reasonable for Jimmer to return structured data.
        BookFetcher fetcher1 = BookFetcher.$.allScalarFields()
                                            .bookStore(BookStoreFetcher.$.allScalarFields())
                                            .authors(AuthorFetcher.$.allScalarFields());
        Book book1 = sqlClient.findById(fetcher1, 1);
        LOGGER.info("book1 = {}", book1);

        // In this example, for the bookStore and authors associations, only the id property is needed, making Jimmer's structured data redundant.
        BookFetcher fetcher2 = BookFetcher.$.allScalarFields().bookStore().authors();
        Book book2 = sqlClient.findById(fetcher2, 1);
        LOGGER.info("book2 = {}", book2);

        // Using @IdView can reduce nesting by one level.
        BookFetcher fetcher3 = BookFetcher.$.allScalarFields().bookStoreId().authorIds();
        Book book3 = sqlClient.findById(fetcher3, 1);
        LOGGER.info("book3 = {}", book3);
    }
}
