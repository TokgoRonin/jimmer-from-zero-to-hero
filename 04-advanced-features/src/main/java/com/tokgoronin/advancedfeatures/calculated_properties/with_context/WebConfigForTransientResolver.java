package com.tokgoronin.advancedfeatures.calculated_properties.with_context;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Profile("complex-calculation")
@Configuration
public class WebConfigForTransientResolver implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new TenantFilterForTransientResolver());
    }
}
