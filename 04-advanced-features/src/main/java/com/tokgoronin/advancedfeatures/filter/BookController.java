package com.tokgoronin.advancedfeatures.filter;

import com.tokgoronin.advancedfeatures.entity.AuthorFetcher;
import com.tokgoronin.advancedfeatures.entity.Book;
import com.tokgoronin.advancedfeatures.entity.BookFetcher;
import com.tokgoronin.advancedfeatures.entity.BookTable;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Profile("tenant-filter")
@RestController
@RequestMapping("/tenant-filter/books")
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

    @GetMapping
    public List<Book> getBooksByName(@RequestParam String name) {
        BookTable table = BookTable.$;
        List<Book> books = sqlClient
                .createQuery(table)
                .where(table.name().eq(name))
                // There is no need to set this condition, TenantFilter will handle it automatically.
                // .where(table.tenant().eq("..."))
                .select(table.fetch(BookFetcher.$.name().edition().tenant()))
                .execute();
        LOGGER.info("query books with tenant filter: {}", books);
        return books;
    }

    @GetMapping("/ignore-filters")
    public List<Book> getBooksByIgnoreFilters(@RequestParam String name) {
        BookTable table = BookTable.$;
        List<Book> books = sqlClient
                // This config will ignore TenantFilter for this query.
                .filters(it -> it.disableByTypes(TenantFilter.class))
                .createQuery(table)
                .where(table.name().eq(name))
                .select(table.fetch(BookFetcher.$.name().edition().tenant()))
                .execute();
        LOGGER.info("query books without tenant filter: {}", books);
        return books;
    }

    @GetMapping("/without-field-level-filter")
    public List<Book> getBooksWithoutFieldLevelFilter(@RequestParam String bookName, @RequestParam Integer edition, @RequestParam String authorName) {
        BookTable table = BookTable.$;
        BookFetcher fetcher = BookFetcher.$
                .name().edition().tenant()
                .authors(AuthorFetcher.$.firstName().lastName());
        return sqlClient.createQuery(table)
                        .where(table.name().eq(bookName))
                        .where(table.edition().eq(edition))
                        .where(table.asTableEx().authors().firstName().eq(authorName))
                        .select(table.fetch(fetcher))
                        .execute();
    }

    @GetMapping("/with-field-level-filter")
    public List<Book> getBooksWithFieldLevelFilter(@RequestParam String bookName, @RequestParam Integer edition, @RequestParam String authorName) {
        BookTable table = BookTable.$;
        BookFetcher fetcher = BookFetcher.$
                .name().edition().tenant()
                .authors(
                        AuthorFetcher.$.firstName().lastName(),
                        // With a field-level filter, you can select only the authors that match this condition.
                        // Otherwise, all associated authors will be included.
                        it -> it.filter(
                                a -> a.where(
                                        Predicate.or(
                                                a.getTable().firstName().eq(authorName),
                                                a.getTable().lastName().eq(authorName)
                                        )
                                )
                        )
                );
        return sqlClient.createQuery(table)
                        .where(table.name().eq(bookName))
                        .where(table.edition().eq(edition))
                        .select(table.fetch(fetcher))
                        .execute();
    }

}
