package com.tokgoronin.advancedfeatures.filter;

import com.tokgoronin.advancedfeatures.entity.Book;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// @Profile("tenant-filter")
// @Component
public class FilterRunner implements ApplicationRunner {

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        sqlClient.findById(Book.class, 1);
    }
}
