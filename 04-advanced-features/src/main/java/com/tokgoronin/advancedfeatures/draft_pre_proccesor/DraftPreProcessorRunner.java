package com.tokgoronin.advancedfeatures.draft_pre_proccesor;

import com.tokgoronin.advancedfeatures.entity.TreeNode;
import com.tokgoronin.advancedfeatures.entity.TreeNodeDraft;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Profile("draft-pre-processor")
@Component
public class DraftPreProcessorRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DraftPreProcessorRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        TreeNode treeNode = TreeNodeDraft.$.produce(draft -> draft
                .setName("draft interceptor")
                .setParentId(1L)
        );
        LOGGER.info("======================First Save======================");
        sqlClient.saveCommand(treeNode).execute();

        // Wait 10 seconds, so that we can check modifiedTime much easier.
        TimeUnit.SECONDS.sleep(10);

        LOGGER.info("======================Second Save======================");
        sqlClient.saveCommand(treeNode).execute();
    }
}
