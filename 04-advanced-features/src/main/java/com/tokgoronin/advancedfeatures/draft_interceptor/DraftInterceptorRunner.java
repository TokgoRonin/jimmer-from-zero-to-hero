package com.tokgoronin.advancedfeatures.draft_interceptor;

import com.tokgoronin.advancedfeatures.entity.TreeNode;
import com.tokgoronin.advancedfeatures.entity.TreeNodeDraft;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.mutation.SaveMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Profile("draft-interceptor")
@Component
public class DraftInterceptorRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DraftInterceptorRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        TreeNode treeNode = TreeNodeDraft.$.produce(draft -> draft
                .setName("draft interceptor")
                // Note: createdTime and modifiedTime are not assigned here; they will be handled by BaseTimeDraftInterceptor.
                // .setCreatedTime(LocalDateTime.now())
                // .setModifiedTime(LocalDateTime.now())
                .setParentId(1L)
        );
        // After using DraftInterceptor, Jimmer will lose the database native UPSERT capability and fallback to SELECT first, then INSERT/UPDATE.
        LOGGER.info("======================First Save======================");
        sqlClient.saveCommand(treeNode).execute();
        // Wait 10 seconds, so that we can check modifiedTime much easier.
        TimeUnit.SECONDS.sleep(10);
        LOGGER.info("======================Second Save======================");
        sqlClient.saveCommand(treeNode).execute();

    }

    public void insertTreeNode() {
        TreeNode treeNode = TreeNodeDraft.$.produce(draft -> draft
                .setName("draft interceptor")
                .setParentId(1L)
                // For INSERT operations, both createdTime and modifiedTime are required.
                .setCreatedTime(LocalDateTime.now())
                .setModifiedTime(LocalDateTime.now())
        );
        sqlClient.saveCommand(treeNode).setMode(SaveMode.INSERT_ONLY).execute();
    }

    public void updateTreeNode() {
        TreeNode treeNode = TreeNodeDraft.$.produce(draft -> draft
                // Usually, UPDATE operations have an ID, but this is not strictly required.
                .setId(25)
                .setName("draft interceptor")
                .setParentId(1L)
                // For UPDATE operations, only modifiedTime needs to be set; createdTime should not be updated.
                // .setCreatedTime(LocalDateTime.now())
                .setModifiedTime(LocalDateTime.now())
        );
        sqlClient.saveCommand(treeNode).setMode(SaveMode.UPDATE_ONLY).execute();
    }
}
