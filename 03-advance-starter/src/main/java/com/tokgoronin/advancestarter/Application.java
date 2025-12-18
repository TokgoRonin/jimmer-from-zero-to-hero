package com.tokgoronin.advancestarter;

import com.tokgoronin.advancestarter.entity.*;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.DraftObjects;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.mutation.DeleteResult;
import org.babyfish.jimmer.sql.ast.mutation.SaveMode;
import org.babyfish.jimmer.sql.ast.mutation.SimpleSaveResult;
import org.babyfish.jimmer.sql.exception.SaveException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootApplication
public class Application {

    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    @Lazy
    @Resource
    JSqlClient sqlClient;

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    ApplicationRunner applicationRunner() {
        return args -> {
            dynamicWhere();
        };
    }

    /**
     * Demonstrates basic single-table CRUD (Create, Read, Update, Delete) operations.
     */
    private void singleTableCRUD() {
        // CREATE: Insert new data
        Author author1 = AuthorDraft.$
                .produce(draft -> draft
                        .setFirstName("John")
                        .setLastName("Willan")
                        .setGender("M")
                        .setCreatedTime(LocalDateTime.now())
                        .setModifiedTime(LocalDateTime.now())
                );

        SimpleSaveResult<Author> insertResult = sqlClient.saveCommand(author1).setMode(SaveMode.INSERT_ONLY).execute();
        logger.info("insertResult: {}", insertResult);

        // READ: Query data
        // In SQL syntax, clauses are written in the order: select -> from -> join on -> where -> group by -> having -> order by -> limit.
        // However, the actual execution order is: from -> join on -> where -> group by -> having -> select -> order by -> limit.
        // For this reason, Jimmer adopts a "select-last" approach, providing the API `sqlClient.createQuery()`
        // instead of `sqlClient.createSelect()` to better align with the logical execution flow.
        AuthorTable table = AuthorTable.$;
        List<Author> authors = sqlClient.createQuery(table)
                                        .where(table.firstName().eq("John"))
                                        .where(table.lastName().eq("Willan"))
                                        .select(table)
                                        .execute();
        logger.info("authors: {}", authors);

        // UPDATE: Modify existing data
        // Method 1: Using an update statement
        Integer updateCount = sqlClient.createUpdate(table)
                                       .set(table.gender(), "F")
                                       .where(table.firstName().eq("John"))
                                       .where(table.lastName().eq("Willan"))
                                       .execute();
        logger.info("updateCount: {}", updateCount);

        // Method 2: Using SaveCommand
        int insertedId = insertResult.getModifiedEntity().id();
        // We can create an object containing only the ID or key properties, and then assign values to the specific properties that need to be modified.
        // Jimmer will use this ID or key to locate the record and perform a partial update, modifying only the fields that have been explicitly set in the draft object.
        // Any properties not set in the draft will be ignored and remain unchanged in the database.
        Author author2 = AuthorDraft.$.produce(draft -> draft.setId(insertedId).setGender("F"));
        SimpleSaveResult<Author> updateResult = sqlClient.saveCommand(author2).setMode(SaveMode.UPDATE_ONLY).execute();
        logger.info("updateResult: {}", updateResult);

        // DELETE: Remove data
        // Method 1: Using a delete statement
        Integer deletedCount = sqlClient.createDelete(table)
                                        .where(table.firstName().eq("John"))
                                        .where(table.lastName().eq("Willan"))
                                        .execute();
        logger.info("deletedCount: {}", deletedCount);

        // Method 2: Using a delete command (by ID)
        DeleteResult deleteResult = sqlClient.deleteById(Author.class, 1);
        logger.info("deleteResult: {}", deleteResult);
    }

    /**
     * Demonstrates various save modes for aggregate roots.
     */
    private void saveMode() {
        Author author1 = AuthorDraft.$
                .produce(draft -> draft
                        .setFirstName("John")
                        .setLastName("Willan")
                        .setGender("M")
                        .setCreatedTime(LocalDateTime.now())
                        .setModifiedTime(LocalDateTime.now())
                );

        // INSERT_ONLY: Always generates an INSERT statement.
        logger.info("SaveMode.INSERT_ONLY    =================================");
        SimpleSaveResult<Author> insertOnlyResult = sqlClient.saveCommand(author1).setMode(SaveMode.INSERT_ONLY).execute();
        int id1 = insertOnlyResult.getModifiedEntity().id();
        sqlClient.deleteById(Author.class, id1);

        // UPDATE_ONLY: Always generates an UPDATE statement.
        logger.info("SaveMode.UPDATE_ONLY    =================================");
        sqlClient.saveCommand(author1).setMode(SaveMode.UPDATE_ONLY).execute();

        // UPSERT: First, checks if an ID or key is provided. Then, generates a SELECT statement to check for data existence.
        // If the data exists, it generates an UPDATE statement; otherwise, it generates an INSERT statement.
        logger.info("SaveMode.UPSERT    =================================");
        // First UPSERT: data does not exist, so an INSERT is generated.
        SimpleSaveResult<Author> upsertResult = sqlClient.saveCommand(author1).setMode(SaveMode.UPSERT).execute();
        int id3 = upsertResult.getModifiedEntity().id();
        // Second UPSERT: data now exists, so an UPDATE is generated.
        sqlClient.saveCommand(author1).execute();

        // Manually unload the two key properties.
        Author authorWithoutIdAndKey = AuthorDraft.$.produce(author1, draft -> {
            DraftObjects.unload(draft, AuthorProps.FIRST_NAME);
            DraftObjects.unload(draft, AuthorProps.LAST_NAME);
        });
        try {
            // When saving an object with neither an ID nor a key, UPSERT mode considers it invalid and throws an exception.
            sqlClient.saveCommand(authorWithoutIdAndKey).execute();
        } catch (SaveException.NeitherIdNorKey e) {
            logger.error("save author neither id nor key, msg: {}", e.getMessage(), e);
        }
        sqlClient.deleteById(Author.class, id3);

        // INSERT_IF_ABSENT: A variant of UPSERT. It inserts if the data does not exist; otherwise, it does nothing.
        logger.info("SaveMode.INSERT_IF_ABSENT    =================================");
        // First time: data does not exist, so an INSERT is generated.
        int id4 = sqlClient.saveCommand(author1).setMode(SaveMode.INSERT_IF_ABSENT).execute().getModifiedEntity().id();
        // Second time: data exists, so it does nothing.
        sqlClient.saveCommand(author1).setMode(SaveMode.INSERT_IF_ABSENT).execute();
        sqlClient.deleteById(Author.class, id4);

        // NON_IDEMPOTENT_UPSERT: A non-idempotent variant of UPSERT.
        // The difference is that UPSERT considers an object without an ID or key as invalid and throws SaveException.NeitherIdNorKey.
        // In contrast, NON_IDEMPOTENT_UPSERT considers such an object valid and always performs an INSERT.
        logger.info("SaveMode.NON_IDEMPOTENT_UPSERT    =================================");
        int id5 = sqlClient.saveCommand(author1).setMode(SaveMode.NON_IDEMPOTENT_UPSERT).execute().getModifiedEntity().id();
        sqlClient.deleteById(Author.class, id5);
        // With neither an ID nor a key, NON_IDEMPOTENT_UPSERT will unconditionally perform an INSERT.
        // How the database handles this (e.g., potential constraint violations) is not Jimmer's concern.
        try {
            sqlClient.saveCommand(authorWithoutIdAndKey).setMode(SaveMode.NON_IDEMPOTENT_UPSERT).execute();
        } catch (Exception e) {
            logger.error("SaveMode.NON_IDEMPOTENT_UPSERT save author neither id nor key, msg: {}", e.getMessage(), e);
        }
    }

    /**
     * Demonstrates dynamic query conditions.
     */
    private void dynamicWhere() {
        String website = "abc";
        BookStoreTable bookStoreTable = BookStoreTable.$;
        sqlClient.createQuery(bookStoreTable)
                 // Method 1: Using whereIf, you have to write all conditions yourself.
                 .whereIf(website != null, bookStoreTable.website().eq(website))
                 .select(bookStoreTable)
                 .execute();

        sqlClient.createQuery(bookStoreTable)
                 // Method 2: Using predicate If, which ignores null and empty strings by default.
                 .where(bookStoreTable.website().eqIf(website))
                 .select(bookStoreTable)
                 .execute();

        // Problems with whereIf
        // 1. Too much boilerplate code affects readability.
        // 2. It rewrites the SQL's handling of null, e.g., `where website = null`.
        website = null;
        sqlClient.createQuery(bookStoreTable)
                 // eq(null) -> isNull() -> is null
                 .whereIf(website == null, bookStoreTable.website().eq(website))
                 // ne(null) -> isNotNull()  -> is not null
                 .whereIf(website == null, bookStoreTable.website().ne(website))
                 .select(bookStoreTable)
                 .execute();
        // 3. In Java, method arguments are evaluated immediately, so both arguments of whereIf are executed instantly.
        // At this point, calling eq(null) on a non-null property will cause an IllegalArgumentException.
        String name = null;
        try {
            sqlClient.createQuery(bookStoreTable)
                     // Even if the first argument is false, the second argument is still evaluated immediately, triggering an IllegalArgumentException.
                     .whereIf(name != null, bookStoreTable.name().eq(name))
                     .select(bookStoreTable)
                     .execute();
        } catch (IllegalArgumentException e) {
            logger.error("IllegalArgumentException: {}", e.getMessage(), e);
        }
        // Solution: Use the lambda version.
        sqlClient.createQuery(bookStoreTable)
                 .whereIf(name != null, () -> bookStoreTable.name().eq(name))
                 .select(bookStoreTable)
                 .execute();
    }
}
