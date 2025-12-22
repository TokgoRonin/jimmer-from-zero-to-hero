package com.tokgoronin.advancedfeatures.interceptor_with_context;

import com.tokgoronin.advancedfeatures.entity.Book;
import com.tokgoronin.advancedfeatures.entity.BookFetcher;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("interceptor-with-context")
@RestController
@RequestMapping("/interceptor-with-context/books")
public class BookController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookController.class);

    @Resource
    JSqlClient sqlClient;

    @PostMapping
    public Book post(@RequestBody Book book) {
        LOGGER.info("book before save: {}", book);
        Book savedBook = sqlClient.saveCommand(book).execute(BookFetcher.$.allScalarFields()).getModifiedEntity();
        LOGGER.info("book after save: {}", savedBook);
        return savedBook;
    }
}
