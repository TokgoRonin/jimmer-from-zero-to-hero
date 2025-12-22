package com.tokgoronin.advancedfeatures.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

public class TenantHandlerInterceptorForFilter implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(TenantHandlerInterceptorForFilter.class);
    private static final String TENANT_HEADER = "tenant";

    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String tenant = request.getHeader(TENANT_HEADER);
        LOGGER.info("get tenant from header, tenant = {}", tenant);
        if (StringUtils.hasText(tenant)) {
            TenantContextForFilter.setTenant(tenant);
        }
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, @Nullable Exception ex) throws Exception {
        TenantContextForFilter.clear();
    }
}
