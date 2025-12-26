package com.tokgoronin.advancedfeatures.calculated_properties;

import com.tokgoronin.advancedfeatures.entity.BookStore;
import com.tokgoronin.advancedfeatures.entity.BookStoreFetcher;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Profile("complex-calculation")
@Component
public class ComplexCalculationRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ComplexCalculationRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Calculated properties must be fetched manually.
        List<BookStore> bookStores = sqlClient.findByIds(BookStoreFetcher.$.name().avgPrice(), List.of(1, 2));
        LOGGER.info("BookStore with complex calculated property avgPrice = {}", bookStores);
    }
}
