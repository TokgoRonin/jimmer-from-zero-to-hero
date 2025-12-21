package com.tokgoronin.advancedfeatures.draft_interceptor;

import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import com.tokgoronin.advancedfeatures.entity.base.BaseTimeDraft;
import com.tokgoronin.advancedfeatures.entity.base.BaseTimeProps;
import org.babyfish.jimmer.ImmutableObjects;
import org.babyfish.jimmer.meta.TypedProp;
import org.babyfish.jimmer.sql.DraftInterceptor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public class BaseTimeDraftInterceptor implements DraftInterceptor<BaseTime, BaseTimeDraft> {

    private static final Logger LOGGER = LoggerFactory.getLogger(BaseTimeDraftInterceptor.class);

    // Note that don't modify the ID and Key properties here.
    @Override
    public void beforeSave(@NonNull BaseTimeDraft draft, @Nullable BaseTime original) {
        LOGGER.info("original: {}", original);
        if (!ImmutableObjects.isLoaded(draft, BaseTimeProps.MODIFIED_TIME)) {
            draft.setModifiedTime(LocalDateTime.now());
        }
        // For INSERT operations, original is null.
        // For UPDATE operations, original is not null.
        if (original == null && !ImmutableObjects.isLoaded(draft, BaseTimeProps.CREATED_TIME)) {
            draft.setCreatedTime(LocalDateTime.now());
        }
    }

    // If you want to access more properties in the original object of beforeSave method, you can use this method to add dependent properties.
    @Override
    public @Nullable Collection<TypedProp<BaseTime, ?>> dependencies() {
        // There is no need to include the ID and Key properties because they are always loaded.
        return List.of(BaseTimeProps.CREATED_TIME, BaseTimeProps.MODIFIED_TIME);
    }
}
