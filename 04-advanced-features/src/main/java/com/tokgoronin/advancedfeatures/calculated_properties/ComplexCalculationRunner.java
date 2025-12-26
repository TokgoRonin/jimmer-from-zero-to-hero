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
        // Note that transient calculated properties must be explicitly included in the fetcher to be populated.
        // For example, the BookStore with ID 3 has no books. By default, the result set from AvgPriceTransientResolver would not include this entry.
        // Jimmer would then throw an IllegalArgumentException when attempting to access 'avgPrice' for ID 3.
        // This is addressed by manually handling defaults or implementing the 'getDefaultValue' method in the resolver.
        List<BookStore> bookStores = sqlClient.findByIds(BookStoreFetcher.$.name().avgPrice(), List.of(1, 2, 3));
        LOGGER.info("BookStore entities with populated transient 'avgPrice' property: {}", bookStores);
    }
}
