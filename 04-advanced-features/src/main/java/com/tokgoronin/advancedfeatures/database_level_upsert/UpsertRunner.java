package com.tokgoronin.advancedfeatures.database_level_upsert;

import com.tokgoronin.advancedfeatures.entity.*;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("database-level-upsert")
@Component
public class UpsertRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(UpsertRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) {
        Author author = AuthorDraft.$.produce(draft -> draft
                .setFirstName("Willian")
                .setLastName("Jack")
                .setGender(Gender.FEMALE)
        );
        sqlClient.saveCommand(author).execute();

        TreeNode treeNode = TreeNodeDraft.$.produce(draft -> draft
                .setName("test database level upsert")
                .setParentId(null)
        );
        LOGGER.info("first save");
        sqlClient.saveCommand(treeNode).execute();

        LOGGER.info("second save");
        sqlClient.saveCommand(treeNode).execute();
    }
}
