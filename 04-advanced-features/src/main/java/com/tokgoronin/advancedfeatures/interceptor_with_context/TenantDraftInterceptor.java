package com.tokgoronin.advancedfeatures.interceptor_with_context;

import com.tokgoronin.advancedfeatures.entity.base.BaseTenant;
import com.tokgoronin.advancedfeatures.entity.base.BaseTenantDraft;
import com.tokgoronin.advancedfeatures.entity.base.BaseTenantProps;
import org.babyfish.jimmer.ImmutableObjects;
import org.babyfish.jimmer.sql.DraftInterceptor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("interceptor-with-context")
@Component
public class TenantDraftInterceptor implements DraftInterceptor<BaseTenant, BaseTenantDraft> {
    @Override
    public void beforeSave(@NonNull BaseTenantDraft draft, @Nullable BaseTenant original) {
        if (!ImmutableObjects.isLoaded(draft, BaseTenantProps.TENANT)) {
            draft.setTenant(TenantContext.getTenant());
        }
    }
}
