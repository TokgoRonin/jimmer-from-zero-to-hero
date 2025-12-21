package com.tokgoronin.advancedfeatures.draft_interceptor;

import com.tokgoronin.advancedfeatures.entity.TreeNode;
import com.tokgoronin.advancedfeatures.entity.TreeNodeDraft;
import com.tokgoronin.advancedfeatures.entity.TreeNodeProps;
import org.babyfish.jimmer.ImmutableObjects;
import org.babyfish.jimmer.sql.DraftInterceptor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

public class TreeNodeDraftInterceptor implements DraftInterceptor<TreeNode, TreeNodeDraft> {
    @Override
    public void beforeSave(@NonNull TreeNodeDraft draft, @Nullable TreeNode original) {
        if (!ImmutableObjects.isLoaded(draft, TreeNodeProps.MODIFIED_TIME)) {
            draft.setModifiedTime(LocalDateTime.now());
        }

        if (original == null && !ImmutableObjects.isLoaded(draft, TreeNodeProps.CREATED_TIME)) {
            draft.setCreatedTime(LocalDateTime.now());
        }
    }
}
