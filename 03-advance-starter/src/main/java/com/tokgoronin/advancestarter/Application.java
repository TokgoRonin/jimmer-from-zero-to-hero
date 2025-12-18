package com.tokgoronin.advancestarter;

import com.tokgoronin.advancestarter.entity.Author;
import com.tokgoronin.advancestarter.entity.AuthorDraft;
import com.tokgoronin.advancestarter.entity.AuthorTable;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.mutation.DeleteResult;
import org.babyfish.jimmer.sql.ast.mutation.SaveMode;
import org.babyfish.jimmer.sql.ast.mutation.SimpleSaveResult;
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
            singleTableCRUD();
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
}
