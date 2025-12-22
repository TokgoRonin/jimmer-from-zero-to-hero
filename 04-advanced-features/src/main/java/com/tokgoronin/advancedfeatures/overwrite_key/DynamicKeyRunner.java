package com.tokgoronin.advancedfeatures.overwrite_key;

import com.tokgoronin.advancedfeatures.entity.Book;
import com.tokgoronin.advancedfeatures.entity.BookDraft;
import com.tokgoronin.advancedfeatures.entity.BookProps;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("overwrite-key")
@Component
public class DynamicKeyRunner implements ApplicationRunner {
    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Book book = BookDraft.$.produce(draft -> draft
                .setName("Override statically configured Key properties in entities at runtime")
                .setEdition(1)
                .setPrice(100.0)
                .setTenant("b")
                .setBookStoreId(2)
        );
        sqlClient.saveCommand(book)
                 .setKeyProps(BookProps.NAME)
                 // .setKeyProps(BookProps.NAME, BookProps.EDITION, BookProps.TENANT)
                 .execute();
    }
}
