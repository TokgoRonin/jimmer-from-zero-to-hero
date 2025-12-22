package com.tokgoronin.advancedfeatures.filter;

import com.tokgoronin.advancedfeatures.entity.base.BaseTenantProps;
import org.babyfish.jimmer.sql.filter.Filter;
import org.babyfish.jimmer.sql.filter.FilterArgs;

public class TenantFilter implements Filter<BaseTenantProps> {
    @Override
    public void filter(FilterArgs<BaseTenantProps> args) {
        String tenant = TenantContextForFilter.getTenant();
        // Note That don't forget the `args.where`
        args.where(args.getTable().tenant().eqIf(tenant));
    }
}
