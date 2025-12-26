package com.tokgoronin.advancedfeatures.calculated_properties.with_context;

import com.tokgoronin.advancedfeatures.entity.BookFetcher;
import com.tokgoronin.advancedfeatures.entity.BookStore;
import com.tokgoronin.advancedfeatures.entity.BookStoreFetcher;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("complex-calculation")
@RestController
@RequestMapping("/book_stores")
public class BookStoreController {
    @Resource
    JSqlClient sqlClient;

    @GetMapping("/{id}")
    public BookStore getBookStoreById(@PathVariable Integer id) {
        BookStoreFetcher fetcher = BookStoreFetcher.$.name().newestBooks(BookFetcher.$.name().edition().tenant());
        return sqlClient.findById(fetcher, id);
    }
}
