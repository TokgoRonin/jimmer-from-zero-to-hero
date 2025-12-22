package com.tokgoronin.advancedfeatures.interceptor_with_context;

public class TenantContext {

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
