package com.tokgoronin.advancedfeatures.enums;

import com.tokgoronin.advancedfeatures.entity.Author;
import com.tokgoronin.advancedfeatures.entity.AuthorDraft;
import com.tokgoronin.advancedfeatures.entity.Gender;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("enums")
@Component
public class EnumRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnumRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Author author = AuthorDraft.$.produce(draft -> draft
                .setFirstName("Jill")
                .setLastName("hone")
                .setGender(Gender.FEMALE)
        );
        int id = sqlClient.saveCommand(author).execute().getModifiedEntity().id();

        Author savedAuthor = sqlClient.findById(Author.class, id);
        LOGGER.info("saved author: {}", savedAuthor);
    }
}
