package com.tokgoronin.advancedfeatures.naming_strategy;

import com.tokgoronin.advancedfeatures.entity.Author;
import com.tokgoronin.advancedfeatures.entity.Book;
import com.tokgoronin.advancedfeatures.entity.BookStore;
import com.tokgoronin.advancedfeatures.entity.TreeNode;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("database-naming-strategy")
@Component
public class DatabaseNamingStrategyRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseNamingStrategyRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) {
        // The easiest way to verify the database naming strategy is to execute arbitrary queries and inspect the SQL logs.
        // In schema.sql, the table names for these three entities have been renamed to t_author, t_book_store, and t_book;
        // therefore, these three SQL queries are expected to execute successfully.
        sqlClient.findById(Author.class, 1);
        sqlClient.findById(BookStore.class, 1);
        sqlClient.findById(Book.class, 1);

        try {
            // However, the table for the TreeNode entity was intentionally kept as 'tree_node' in schema.sql.
            // Consequently, this SQL query is expected to fail.
            sqlClient.findById(TreeNode.class, 1);
        } catch (Exception e) {
            LOGGER.error("query TreeNode error, msg: {}", e.getMessage(), e);
        }
    }
}
