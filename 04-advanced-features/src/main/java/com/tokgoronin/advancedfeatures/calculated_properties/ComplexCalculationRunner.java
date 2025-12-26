package com.tokgoronin.advancedfeatures.calculated_properties;

import com.tokgoronin.advancedfeatures.entity.BookFetcher;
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
        LOGGER.info("Scenario 1: Fetching simple value complex calculated property (avgPrice)");
        // Note that transient calculated properties must be explicitly included in the fetcher to be populated.
        // For example, the BookStore with ID 3 has no books. By default, the result set from AvgPriceTransientResolver would not include this entry.
        // Jimmer would then throw an IllegalArgumentException when attempting to access 'avgPrice' for ID 3.
        // This is addressed by manually handling defaults or implementing the 'getDefaultValue' method in the resolver.
        List<BookStore> bookStoresWithAvgPrice = sqlClient.findByIds(BookStoreFetcher.$.name().avgPrice(), List.of(1, 2, 3));
        LOGGER.info("BookStore entities with populated transient 'avgPrice' property: {}", bookStoresWithAvgPrice);

        LOGGER.info("Scenario 2: Fetching entity-type complex calculated property (mostExpensiveBook) with associated properties");
        BookStoreFetcher fetcherWithMostExpensiveBook = BookStoreFetcher
                .$.name()
                  // When the computed result of a complex calculated property is an associated object, 
                  // you can continue to fetch other properties of that associated object. 
                  // This is why the second generic parameter of 'MostExpensiveBookResolver' is the ID type of the 'Book' entity.
                  .mostExpensiveBook(BookFetcher.$.name().edition().price());
        List<BookStore> bookStoresWithMostExpensiveBook = sqlClient.findByIds(fetcherWithMostExpensiveBook, List.of(1, 2, 3));
        LOGGER.info("BookStore entities with populated transient 'mostExpensiveBook' property: {}", bookStoresWithMostExpensiveBook);
        
        LOGGER.info("Scenario 3: Fetching collection-type complex calculated property (newestBooks) with associated properties");
        // When the data type of a complex calculated property is a collection of associated objects, 
        // you can also continue to fetch other properties of those associated objects.
        BookStoreFetcher fetcherWithNewestBooks = BookStoreFetcher.$.name().newestBooks(BookFetcher.$.name().edition());
        List<BookStore> bookStoresWithNewestBooks = sqlClient.findByIds(fetcherWithNewestBooks, List.of(1, 2, 3));
        LOGGER.info("BookStore entities with complex calculated property 'newestBooks': {}", bookStoresWithNewestBooks);
    }
}
