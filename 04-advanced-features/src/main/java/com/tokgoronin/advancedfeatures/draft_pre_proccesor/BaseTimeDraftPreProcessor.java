package com.tokgoronin.advancedfeatures.draft_pre_proccesor;

import com.tokgoronin.advancedfeatures.entity.base.BaseTimeDraft;
import com.tokgoronin.advancedfeatures.entity.base.BaseTimeProps;
import org.babyfish.jimmer.ImmutableObjects;
import org.babyfish.jimmer.sql.DraftPreProcessor;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * Using a {@code DraftInterceptor} causes Jimmer to abandon the native database UPSERT
 * and fall back to a {@code SELECT} followed by an {@code INSERT} or {@code UPDATE}.
 * This introduces a performance overhead. In many cases, we prefer to use the native
 * database UPSERT to complete the operation in a single SQL statement.
 * <p>
 * To achieve this, there is only one way: all necessary properties must be set before the data is saved.
 * {@code DraftPreProcessor} is designed for this purpose. Jimmer invokes the {@code DraftPreProcessor}
 * before the data is saved.
 * <p>
 * There is a trade-off: {@code DraftPreProcessor} gains the ability to use native database UPSERT
 * but loses the ability to distinguish between INSERT and UPDATE operations.
 * <p>
 * The workflows for each are as follows:
 * <ul>
 *     <li>{@code DraftInterceptor}: Data -> On Save -> SELECT -> DraftInterceptor -> INSERT/UPDATE</li>
 *     <li>{@code DraftPreProcessor}: Data -> Before Save -> DraftPreProcessor -> UPSERT</li>
 * </ul>
 */
public class BaseTimeDraftPreProcessor implements DraftPreProcessor<BaseTimeDraft> {

    private static final Logger LOGGER = LoggerFactory.getLogger(BaseTimeDraftPreProcessor.class);

    @Override
    public void beforeSave(@NonNull BaseTimeDraft draft) {
        LOGGER.info("draft = {}", draft);
        // No matter this is an INSERT operation or UPDATE operation, the `modifiedTime` should always be set.
        if (!ImmutableObjects.isLoaded(draft, BaseTimeProps.MODIFIED_TIME)) {
            draft.setModifiedTime(LocalDateTime.now());
        }
        // The `createdTime` should only be set during an INSERT operation, so this code block should be commented out or removed.
        // Otherwise, `createdTime` will be updated during an UPDATE operation which is not what we want.
        // if (!ImmutableObjects.isLoaded(draft, BaseTimeProps.CREATED_TIME)) {
        //     draft.setCreatedTime(LocalDateTime.now());
        // }
    }
}
