package com.tokgoronin.advancedfeatures.calculated_properties.with_context;

public class TenantContextForTransientResolver {
    private static final ThreadLocal<String> TENANT_HOLDER = new ThreadLocal<>();

    public static void setTenant(String tenant) {
        TENANT_HOLDER.set(tenant);
    }

    public static String getTenant() {
        return TENANT_HOLDER.get();
    }

    public static void clear() {
        TENANT_HOLDER.remove();
    }
}
