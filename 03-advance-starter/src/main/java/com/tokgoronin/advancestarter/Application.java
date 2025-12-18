package com.tokgoronin.advancestarter;

import com.tokgoronin.advancestarter.entity.*;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.DraftObjects;
import org.babyfish.jimmer.sql.DissociateAction;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.Expression;
import org.babyfish.jimmer.sql.ast.mutation.AssociatedSaveMode;
import org.babyfish.jimmer.sql.JoinType;
import org.babyfish.jimmer.sql.ast.mutation.DeleteResult;
import org.babyfish.jimmer.sql.ast.mutation.SaveMode;
import org.babyfish.jimmer.sql.ast.mutation.SimpleSaveResult;
import org.babyfish.jimmer.sql.ast.tuple.Tuple6;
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

import static org.babyfish.jimmer.sql.ast.Predicate.not;
import static org.babyfish.jimmer.sql.ast.Predicate.or;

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
            complexDelete();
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

    /**
     * Demonstrates tuple mode and Fetcher.
     */
    private void tupleAndFetcher() {
        AuthorTable table = AuthorTable.$;
        // Method 1: Tuple mode
        // `select tuple` is more aligned with SQL syntax, but has poor readability.
        List<Tuple6<Integer, String, String, String, LocalDateTime, LocalDateTime>> selectByTuple =
                sqlClient.createQuery(table)
                         .where(table.id().eq(1))
                         .select(
                                 table.id(),
                                 table.firstName(),
                                 table.lastName(),
                                 table.gender(),
                                 table.createdTime(),
                                 table.modifiedTime()
                         )
                         .execute();
        logger.info("selectByTuple: {}", selectByTuple);
        // To convert it into a readable object, you need to handle it manually.
        List<Author> tupleToList = selectByTuple.stream()
                                                .map(tuple -> AuthorDraft.$
                                                        .produce(draft -> draft
                                                                .setId(tuple.get_1())
                                                                .setFirstName(tuple.get_2())
                                                                .setLastName(tuple.get_3())
                                                                .setGender(tuple.get_4())
                                                                .setCreatedTime(tuple.get_5())
                                                                .setModifiedTime(tuple.get_6())
                                                        )).toList();
        logger.info("tupleToList: {}", tupleToList);

        // Method 2: Fetcher, which has excellent readability and is convenient to use.
        List<Author> selectByFetcher = sqlClient.createQuery(table)
                                                .where(table.id().eq(1))
                                                .select(
                                                        table.fetch(
                                                                // With Fetcher, the 'id' property is mandatory and implicit. Besides that, you can specify any properties you want to fetch, and they will be automatically encapsulated into an entity type.
                                                                AuthorFetcher.$.firstName().lastName().gender().createdTime().modifiedTime()
                                                        )
                                                )
                                                .execute();
        // The above query is equivalent to:
        // sqlClient.findById(Author.class, 1);
        logger.info("selectByFetcher: {}", selectByFetcher);
        // Combined with its dynamic nature, you can just specify the properties you want, eliminating the need for numerous DTO types.
        Author author = sqlClient.createQuery(table)
                                 .where(table.id().eq(1))
                                 .select(
                                         table.fetch(
                                                 // Here, createdTime and modifiedTime are not fetched.
                                                 AuthorFetcher.$.firstName().lastName().gender()
                                         )
                                 )
                                 .fetchOne();
        logger.info("author: {}", author);
        // The above query is equivalent to:
        // AuthorFetcher authorFetcher = AuthorFetcher.$.firstName().lastName().gender();
        // Author byId = sqlClient.findById(authorFetcher, 1);

        // Even though `select` supports a maximum of 9 columns, these 9 columns can be arbitrarily complex objects.
        // For example, the following query selects two columns:
        // the first is 'id',
        // and the second is an object fetched using a Fetcher, containing 'id', 'firstName', and 'lastName'.
        // Therefore, `select` can actually handle any number of columns.
        sqlClient.createQuery(table)
                 .where(table.id().eq(1))
                 .select(
                         table.id(),
                         table.fetch(AuthorFetcher.$.firstName().lastName())
                 )
                 .execute();
    }

    /**
     * Demonstrates the use of Fetcher.
     */
    private void fetcher() {
        AuthorTable table = AuthorTable.$;
        Author author1 = sqlClient.createQuery(table)
                                  .where(table.id().eq(1))
                                  .select(
                                          table.fetch(
                                                  // Select whatever properties you want.
                                                  AuthorFetcher.$.firstName().lastName().gender().createdTime().modifiedTime()
                                          )
                                  )
                                  .fetchOne();
        logger.info("author1: {}", author1);

        Author authorByAllScalarFields = sqlClient.createQuery(table)
                                                  .where(table.id().eq(1))
                                                  .select(
                                                          table.fetch(
                                                                  // Fetch all scalar fields, but not association properties.
                                                                  AuthorFetcher.$.allScalarFields()
                                                          )
                                                  )
                                                  .fetchOne();
        logger.info("authorByAllScalarFields: {}", authorByAllScalarFields);

        Author authorByAllTableFields = sqlClient.createQuery(table)
                                                 .where(table.id().eq(1))
                                                 .select(
                                                         table.fetch(
                                                                 // Fetch all fields in the table.
                                                                 // Typically, reference associations (one-to-one, many-to-one) store a foreign key column in the current table.
                                                                 // Therefore, allTableFields will fetch these foreign key columns in addition to what allScalarFields fetches.
                                                                 // It then encapsulates them into an associated object containing only the ID property.
                                                                 AuthorFetcher.$.allTableFields()
                                                         )
                                                 )
                                                 .fetchOne();
        logger.info("author3: {}", authorByAllTableFields);

        Author author4 = sqlClient.createQuery(table)
                                  .where(table.id().eq(1))
                                  .select(table)
                                  .fetchOne();
        logger.info("author4: {}", author4);

        sqlClient.createQuery(table)
                 .where(table.id().eq(1))
                 .select(
                         table.fetch(
                                 // Negative properties
                                 // Use allScalarFields() to fetch all scalar properties, but exclude createdTime and modifiedTime.
                                 AuthorFetcher.$.allScalarFields().createdTime(false).modifiedTime(false)
                         )
                 )
                 .fetchOne();

    }

    /**
     * Demonstrates logical AND, OR, and NOT operations.
     */
    private void andOrNot() {
        AuthorTable table = AuthorTable.$;
        // Logical AND
        // Method 1: Chained where clauses
        sqlClient.createQuery(table)
                 .where(table.firstName().eq("John"))
                 .where(table.lastName().eq("Willan"))
                 .select(table)
                 .execute();
        // Method 2: Multiple conditions in a single where clause
        sqlClient.createQuery(table)
                 .where(
                         table.firstName().eq("John"),
                         table.lastName().eq("Willan")
                 )
                 .select(table)
                 .execute();

        // Logical OR
        sqlClient.createQuery(table)
                 .where(
                         or(
                                 table.firstName().eq("John"),
                                 table.lastName().eq("Willan")
                         )
                 )
                 .select(table)
                 .execute();

        // Logical NOT
        sqlClient.createQuery(table)
                 // The most basic way: Predicate.not()
                 .where(not(table.firstName().eq("John")))
                 // However, most DSLs provide an overloaded version for direct negation, for example, the condition above is equivalent to ne().
                 .where(table.firstName().ne("John"))
                 .select(table)
                 .execute();

        BookTable bookTable = BookTable.$;
        sqlClient.createQuery(bookTable)
                 // Even if not() is used, it doesn't necessarily mean the database's `NOT` keyword or function will be used.
                 // The desired effect here is to negate `price >= 80.0`. Using the database keyword directly would be: `NOT price >= 80.0`.
                 // However, the generated SQL is `price < 80.0`.
                 // Jimmer rewrites the SQL for not(), but guarantees that the rewritten effect is consistent with the original.
                 .where(not(bookTable.price().ge(80.0)))
                 .select(bookTable)
                 .execute();
    }

    /**
     * Demonstrates saving data across multiple tables.
     */
    private void complexSave() {
        // CREATE
        // When saving a BookStore, also save its associated Books.
        // Method 1: Starting from BookStore
        BookStore bookStore1 = BookStoreDraft.$.produce(draft -> draft
                .setName("book store 3")
                .addIntoBooks(bookDraft -> bookDraft
                        .setName("jimmer from zero to hero")
                        .setEdition(1)
                        .setPrice(100.0)
                        .setTenant("a")
                )
                .addIntoBooks(bookDraft -> bookDraft
                        .setName("jimmer from zero to hero")
                        .setEdition(2)
                        .setPrice(99.0)
                        .setTenant("a")
                )
        );
        sqlClient.saveCommand(bookStore1).execute();
        // Equivalent to:
        // sqlClient.getEntities()
        //          .saveCommand(bookStore1)
        //          .setMode(SaveMode.UPSERT)
        //          .setAssociatedModeAll(AssociatedSaveMode.REPLACE)
        //          .execute();

        // Method 2: Starting from Book
        Book book1 = BookDraft.$.produce(draft -> draft
                .setName("jimmer from zero to hero")
                .setEdition(3)
                .setPrice(100.0)
                .setTenant("a")
                .applyBookStore(bookStoreDraft -> bookStoreDraft.setName("book store 4"))
        );
        Book book2 = BookDraft.$.produce(draft -> draft
                .setName("jimmer from zero to hero")
                .setEdition(4)
                .setPrice(100.0)
                .setTenant("a")
                .applyBookStore(bookStoreDraft -> bookStoreDraft.setName("book store 4"))
        );
        List<Book> bookList = List.of(book1, book2);
        sqlClient.saveEntitiesCommand(bookList).execute();

        // Both methods can achieve the goal. In real business scenarios, you should choose the appropriate method flexibly.
        // For example, a common scenario is to save all of a user's tags when saving the user entity.
        // Although both methods work, using the user as the aggregate root is more aligned with the business logic.
    }

    /**
     * Demonstrates save modes for associated objects.
     */
    private void associatedMode() {
        // This section focuses on the save modes for associated objects.
        // For simplicity, we will only use the id and a few necessary properties, instead of setting all properties.
        // Before demonstration, you need to add @OnDissociate(DissociateAction.DELETE) to Book.bookStore, otherwise dissociation will cause an error.

        // First, query the BookStore with id=1 and its associated Books (books 1 to 9) from the database.
        BookStoreFetcher bookStoreFetcher = BookStoreFetcher.$.books();
        BookStore existingBookStore = sqlClient.findById(bookStoreFetcher, 1);
        logger.info("existingBookStore: {}", existingBookStore);

        // REPLACE: The default mode. Similar to the UPSERT save mode for aggregate roots, it performs an UPSERT decision for each associated object:
        // - If it exists in the data structure to be saved but not in the database, it is inserted.
        // - If it exists in both the data structure to be saved and the database, it is updated.
        // - If it does not exist in the data structure to be saved but exists in the database, the record in the database is deleted.
        // This mode is suitable for full-data scenarios, where the data structure being saved represents the complete dataset.
        logger.info("Associated Object Save Mode: REPLACE=============================================================================");
        BookStore bookStoreForReplace = BookStoreDraft.$
                .produce(draft -> draft.setId(1)
                                       // These 5 books remain unchanged.
                                       .addIntoBooks(book -> book.setId(1))
                                       .addIntoBooks(book -> book.setId(2))
                                       .addIntoBooks(book -> book.setId(3))
                                       .addIntoBooks(book -> book.setId(4))
                                       .addIntoBooks(book -> book.setId(5))
                                       // The book with id=6 has its price updated.
                                       .addIntoBooks(book -> book.setId(6).setPrice(99.99))
                                       // Books 7, 8, and 9 are intentionally commented out. In REPLACE mode, since these records exist in the database but not in the data being saved, they will be dissociated (deleted).
                                       // .addIntoBooks(book -> book.setId(7))
                                       // .addIntoBooks(book -> book.setId(8))
                                       // .addIntoBooks(book -> book.setId(9))
                                       // Based on the two key properties, name and edition, it can be determined that this book does not exist in the database, so this record will be inserted.
                                       .addIntoBooks(book -> book
                                               .setName("jimmer from zero to hero")
                                               .setEdition(1)
                                               .setPrice(100.0)
                                               .setTenant("a")
                                       )
                );
        sqlClient.saveCommand(bookStoreForReplace)
                 // Set the save mode to REPLACE for all associated properties.
                 .setAssociatedModeAll(AssociatedSaveMode.REPLACE)
                 // You can use the following method to set the associated object save mode for specific association properties individually.
                 // .setAssociatedMode(BookProps.BOOK_STORE, AssociatedSaveMode.REPLACE)
                 // .setAssociatedMode(BookProps.AUTHORS, AssociatedSaveMode.REPLACE)
                 .execute();
        // Equivalent to the following: the default aggregate root save mode is UPSERT, and the save mode for all associated objects is REPLACE.
        // sqlClient.saveCommand(bookStoreForReplace).execute();

        // MERGE: Similar to REPLACE mode, but with the difference that it does not delete records that exist in the database but not in the saved data.
        logger.info("Associated Object Save Mode: MERGE=============================================================================");
        BookStore bookStoreForMerge = BookStoreDraft.$
                .produce(draft -> draft.setId(1)
                                       // Found by ID, so the price is updated.
                                       .addIntoBooks(book -> book.setId(1).setPrice(99.99))
                                       // Queried by the two key properties, name and edition, the record does not exist in the database, so it is inserted.
                                       .addIntoBooks(book -> book
                                               .setName("jimmer from zero to hero")
                                               .setEdition(2)
                                               .setPrice(200.0)
                                               .setTenant("a")
                                       )
                );
        // Observe the SQL; other books will not be dissociated (deleted).
        sqlClient.saveCommand(bookStoreForMerge)
                 .setAssociatedModeAll(AssociatedSaveMode.MERGE)
                 .execute();

        // APPEND: Directly generates and executes an INSERT statement without checking for data existence beforehand. If the data being inserted already exists in the database, an exception will be thrown.
        logger.info("Associated Object Save Mode: APPEND=============================================================================");
        try {
            BookStore bookStoreForAppend1 = BookStoreDraft.$
                    .produce(draft -> draft.setId(1)
                                           // A record with the same name and edition was already added in the previous step, so the insertion here will fail.
                                           .addIntoBooks(book -> book
                                                   .setName("jimmer from zero to hero")
                                                   .setEdition(2)
                                                   .setPrice(200.0)
                                                   .setTenant("a")
                                           )
                    );
            sqlClient.saveCommand(bookStoreForAppend1)
                     .setAssociatedModeAll(AssociatedSaveMode.APPEND)
                     .execute();
        } catch (SaveException.NotUnique e) {
            logger.error("SaveException$NotUnique: {}", e.getMessage(), e);
        }
        BookStore bookStoreForAppend2 = BookStoreDraft.$
                .produce(draft -> draft.setId(1)
                                       // A book with this name and edition does not exist in the database, so it can be inserted successfully.
                                       .addIntoBooks(book -> book
                                               .setName("jimmer from zero to hero")
                                               .setEdition(3)
                                               .setPrice(200.0)
                                               .setTenant("a")
                                       )
                );
        sqlClient.saveCommand(bookStoreForAppend2)
                 .setAssociatedModeAll(AssociatedSaveMode.APPEND)
                 .execute();

        // APPEND_IF_ABSENT: First checks if the data exists based on the ID or Key properties. If it does not exist, it is inserted; otherwise, nothing is done (the insert operation is abandoned).
        logger.info("Associated Object Save Mode: APPEND_IF_ABSENT=============================================================================");
        BookStore bookStoreForAppendIfAbsent = BookStoreDraft.$
                .produce(draft -> draft.setId(1)
                                       // The book with id=1 already exists in the database. Even if a new value is set for the price, it will be ignored.
                                       .addIntoBooks(book -> book.setId(1).setPrice(99.99))
                                       // The data is not found by Key, so it is inserted.
                                       .addIntoBooks(book -> book
                                               .setName("jimmer from zero to hero")
                                               .setEdition(4)
                                               .setPrice(200.0)
                                               .setTenant("a")
                                       )
                );
        sqlClient.saveCommand(bookStoreForAppendIfAbsent)
                 .setAssociatedModeAll(AssociatedSaveMode.APPEND_IF_ABSENT)
                 .execute();

        // VIOLENTLY_REPLACE: First, violently deletes all associated data of the aggregate root object from the database, and then INSERTs all associated objects.
        // This mode is not recommended due to severe performance issues with large amounts of data.
        // It is only recommended for use in scenarios where the associated object has neither an ID nor a Key property, making it impossible to determine uniqueness.
        logger.info("Associated Object Save Mode: VIOLENTLY_REPLACE=============================================================================");
        BookStore bookStoreForViolentlyReplace = BookStoreDraft.$
                .produce(draft -> draft.setId(1)
                                       // All books associated with the bookStore will be deleted, and then this new record will be re-INSERTed.
                                       .addIntoBooks(book -> book
                                               .setName("jimmer from zero to hero")
                                               .setEdition(5)
                                               .setPrice(200.0)
                                               .setTenant("a")
                                       )
                );
        sqlClient.saveCommand(bookStoreForViolentlyReplace)
                 .setAssociatedModeAll(AssociatedSaveMode.VIOLENTLY_REPLACE)
                 .execute();
    }

    /**
     * Demonstrates multi-table queries using chained joins and different join types.
     */
    private void chainedJoinAndJoinType() {
        BookTable bookTable = BookTable.$;
        // BookStoreTable bookStoreTable = BookStoreTable.$;
        // All associations must be configured as association properties in the entity.
        // Jimmer does not provide explicit joins (except weakjoin, which is not discussed here).
        // Example: The following join on does not exist
        // sqlClient.createQuery(bookTable)
        //         .join(bookStoreTable)
        //         .on(bookTable.bookStoreId().eq(bookStoreTable.id()));

        // In Jimmer, chained joins can be used in many places, not just in `where` and `select` clauses.
        logger.info("join by where");
        sqlClient.createQuery(bookTable)
                 // `bookTable.bookStore()` is a chained join, representing a join from the `book` table to the `book_store` table.
                 // By default, the generated SQL is: `book join book_store on book.store_id = book_store.id`.
                 // Note: A `join` is not always generated.
                 // This is because Jimmer checks the entity configuration to determine whether the association uses a real or a fake foreign key in the database.
                 // Real foreign key: `book.store_id` is equal to `book_store.id`, a consistency guaranteed by the database. In this case, Jimmer will not generate a join, but will directly use `book.store_id`.
                 // Fake foreign key: `book.store_id` is not guaranteed to be equal to `book_store.id`. Jimmer will always generate a join statement.
                 // You can add `@JoinColumn(name = "store_id", foreignKeyType = ForeignKeyType.FAKE)` to the `bookStore` association in the `Book` entity,
                 // and modify the database to remove the real foreign key, then observe the change in the generated SQL.
                 // On a Table type, you can directly access reference associations, but not collection associations.
                 .where(bookTable.bookStore().id().eq(1))
                 // Using any property other than a foreign key or primary key will definitely generate a join statement
                 // .where(bookTable.bookStore().name().eq("MAINING"))
                 // `book` and `author` have a many-to-many association, it is collection associations. You must use `asTableEx()` before you can join to `authors()`.
                 // .where(bookTable.asTableEx().authors().id().eq(1))
                 .select(
                         bookTable.id(),
                         bookTable.name(),
                         bookTable.edition(),
                         bookTable.price()
                 )
                 .execute();

        logger.info("join by select");
        sqlClient.createQuery(bookTable)
                 .select(
                         bookTable.id(),
                         bookTable.name(),
                         bookTable.edition(),
                         bookTable.price(),
                         // Joins can also be used in the `select` clause.
                         bookTable.bookStore().id()
                 )
                 .execute();

        logger.info("collection association potential pagination security issues");
        // Prerequisite: The count we are interested in is the count of the aggregate root.
        var query = sqlClient.createQuery(bookTable)
                             .where(bookTable.id().eq(1))
                             .select(
                                     bookTable.id(),
                                     bookTable.name(),
                                     bookTable.edition(),
                                     bookTable.price(),
                                     // `book` and `author` have a many-to-many association, it is collection associations.
                                     // You must use `asTableEx()` before you can join to `authors()`.
                                     bookTable.asTableEx().authors().id(),
                                     bookTable.asTableEx().authors().firstName(),
                                     bookTable.asTableEx().authors().lastName()
                             );
        long count = query.fetchUnlimitedCount();
        // Theoretically, for the aggregate root `book`, the count should be 1.
        logger.info("count = {}", count);
        var booksByTuple3 = query.execute();
        logger.info("booksByTuple3 : {}", booksByTuple3);

        // Using a Fetcher avoids pagination security issues.
        logger.info("there are no pagination security issues using Fetcher");
        var queryByFetcher = sqlClient.createQuery(bookTable)
                                      .where(bookTable.id().eq(1))
                                      .select(bookTable.fetch(
                                              BookFetcher.$.name().edition().price()
                                                           .authors(AuthorFetcher.$.firstName().lastName())
                                      ));
        long countByFetcher = queryByFetcher.fetchUnlimitedCount();
        logger.info("countByFetcher : {}", countByFetcher);
        List<Book> booksByFetcher = queryByFetcher.execute();
        logger.info("booksByFetcher : {}", booksByFetcher);


        logger.info("4 types of join");
        // INNER JOIN
        List<Book> booksByInnerJoin = sqlClient.createQuery(bookTable)
                                               .where(bookTable.bookStore(JoinType.INNER).id().eq(1))
                                               .select(bookTable)
                                               .execute();
        logger.info("booksByInnerJoin : {}", booksByInnerJoin);
        // LEFT JOIN
        List<Book> booksByLeftJoin = sqlClient.createQuery(bookTable)
                                              .where(bookTable.bookStore(JoinType.LEFT).id().eq(1))
                                              .select(bookTable)
                                              .execute();
        logger.info("booksByLeftJoin : {}", booksByLeftJoin);
        // RIGHT JOIN
        List<Book> booksByRightJoin = sqlClient.createQuery(bookTable)
                                               .where(bookTable.bookStore(JoinType.RIGHT).id().eq(1))
                                               .select(bookTable)
                                               .execute();
        logger.info("booksByRightJoin : {}", booksByRightJoin);
        // FULL JOIN
        List<Book> booksByFullJoin = sqlClient.createQuery(bookTable)
                                              .where(bookTable.bookStore(JoinType.FULL).id().eq(1))
                                              .select(bookTable)
                                              .execute();
        logger.info("booksByFullJoin : {}", booksByFullJoin);

        sqlClient.createQuery(bookTable)
                 // With a fake foreign key, `bookTable.bookStoreId()` represents the fake foreign key column `store_id` in the current `book` table.
                 .where(bookTable.bookStoreId().eq(1))
                 // Whereas `bookTable.bookStore().id()` represents the primary key `id` of the associated `book_store` table.
                 // .where(bookTable.bookStore().id().eq(1))
                 .select(bookTable)
                 .execute();
    }

    /**
     * Demonstrates dynamic joins in multi-table queries.
     */
    private void dynamicJoin() {
        BookTable table = BookTable.$;
        // Integrated with dynamic query conditions, a join is only performed when the query condition is valid.
        sqlClient.createQuery(table)
                 // No join will be generated here because `eqIf` ignores null and empty strings by default.
                 .where(table.bookStore().id().eqIf(null))
                 // A join will be generated here because 1 != null.
                 .where(table.bookStore().id().eqIf(1))
                 // A join will also be generated here because "MINING".equalsIgnoreCase("mining") is true.
                 .where(table.bookStore().name().eqIf("MINING".equalsIgnoreCase("mining"), "MAINNING"))
                 .select(table)
                 .execute();
    }

    /**
     * Demonstrates table join optimization in multi-table queries.
     */
    private void optimizeTableJoin() {
        BookTable table = BookTable.$;
        // This query uses `table.bookStore()` twice, representing two joins.
        // However, Jimmer automatically optimizes table joins, and the actual generated SQL has only one join.
        // So feel free to use joins; Jimmer will handle the optimization.
        sqlClient.createQuery(table)
                 .where(table.bookStore().id().eq(1))
                 .where(table.bookStore().name().eq("MINING"))
                 .select(table)
                 .execute();
    }

    /**
     * Demonstrates the use of subqueries in multi-table queries.
     */
    private void subQuery() {
        BookTable table = BookTable.$;

        // Single-column subquery
        List<Book> books1 = sqlClient.createQuery(table)
                                     .where(
                                             table.edition().eq(
                                                     sqlClient.createSubQuery(table)
                                                              .select(table.edition().max())
                                                     // Subqueries do not need to end with .execute()
                                             )
                                     )
                                     .select(table)
                                     .execute();
        // Multiple-column subquery
        List<Book> books2 = sqlClient.createQuery(table)
                                     // Java does not have a native tuple type, so we use Jimmer's `Expression.tuple()`.
                                     // This simulated tuple supports a maximum of 9 columns.
                                     .where(Expression.tuple(table.name(), table.edition())
                                                      .in(
                                                              sqlClient.createSubQuery(table)
                                                                       .groupBy(table.name())
                                                                       .select(table.name(), table.edition().max())
                                                              // Subqueries do not need to end with .execute()
                                                      )
                                     )
                                     .select(table)
                                     .execute();
    }

    /**
     * Demonstrates implicit subqueries for collection associations.
     */
    private void implicitSubquery() {
        // Implicit Subquery: Designed for collection associations to simplify subqueries and avoid pagination security issues.
        BookTable table = BookTable.$;
        List<Book> books1 = sqlClient.createQuery(table)
                                     // You can use reference associations directly.
                                     // .where(table.bookStore().id().eq(1))
                                     // But you cannot use collection associations directly.
                                     // .where(table.authors().firstName().eq("Alex"))
                                     // You must use `asTableEx()` before using a collection association. This approach will generate a join statement.
                                     .where(table.asTableEx().authors().firstName().eq("Alex"))
                                     // This is an implicit subquery, which generates an `EXISTS` statement,
                                     // offers better performance, and has no pagination security issues.
                                     .where(table.authors(author -> author.firstName().eq("Alex")))
                                     .select(table)
                                     .execute();
        logger.info("books1 : {}", books1);

        // The implicit subquery above is equivalent to this regular subquery. The implicit subquery is clearly much simpler.
        AuthorTableEx authorTableEx = AuthorTableEx.$;
        List<Book> books2 = sqlClient.createQuery(table)
                                     .where(
                                             table.id().in(
                                                     sqlClient.createSubQuery(authorTableEx)
                                                              .where(authorTableEx.firstName().eq("Alex"))
                                                              .select(authorTableEx.books().id())
                                             )
                                     )
                                     .select(table)
                                     .execute();
        logger.info("books2 : {}", books2);
    }

    /**
     * Demonstrates the use of Fetcher in complex multi-table queries.
     */
    private void complexFetcher() {
        logger.info("by default, the associated object only contains the id property");
        BookFetcher fetcher1 = BookFetcher.$.allScalarFields()
                                            .bookStore()
                                            .authors();
        Book bookBySimpleFetcher = sqlClient.findById(fetcher1, 1);
        logger.info("bookBySimpleFetcher : {}", bookBySimpleFetcher);

        logger.info("To fetch additional properties of an associated object, you must specify an Fetcher for it.");
        BookFetcher fetcher2 = BookFetcher.$.allScalarFields()
                                            .bookStore(BookStoreFetcher.$.name())
                                            .authors(AuthorFetcher.$.firstName().lastName());
        Book bookByComplexFetcher = sqlClient.findById(fetcher2, 1);
        logger.info("bookByComplexFetcher : {}", bookByComplexFetcher);

        // How Fetcher works in multi-table scenarios:
        // 1. First, it queries the properties of the aggregate root.
        // 2. Then, based on the association property definitions in the entity, it loads the associated objects, i.e., queries them by ID.
        logger.info("Fetcher performs a structured query, which is different from the flat-data approach of traditional SQL queries.");
        BookTable bookTable = BookTable.$;
        // tuple, more aligned with the SQL way.
        logger.info("Multi-table query, using a tuple to return flat data.");
        var booksByTuple = sqlClient.createQuery(bookTable)
                                    .where(bookTable.asTableEx().authors().firstName().eq("Alex"))
                                    .select(
                                            bookTable.id(),
                                            bookTable.name(),
                                            bookTable.edition(),
                                            bookTable.price(),
                                            bookTable.bookStore().id(),
                                            bookTable.bookStore().name(),
                                            bookTable.asTableEx().authors().id(),
                                            bookTable.asTableEx().authors().firstName(),
                                            bookTable.asTableEx().authors().lastName()
                                    )
                                    .execute();
        logger.info("booksByTuple : {}", booksByTuple);

        // In Jimmer, all query conditions apply to the aggregate root query. Associated objects are loaded only by the ID defined in the entity's association property.
        // The only condition used for loading is the ID:
        // - reference associations use the foreign key ID from the aggregate root,
        // - while collection associations use the aggregate root's ID to query through a middle table.
        // Therefore, this situation may occur: in an implicit subquery, even though a condition is specified for a collection association, the query result may contain other data.
        List<Book> booksByFetcher = sqlClient.createQuery(bookTable)
                                             .where(bookTable.authors(author -> author.firstName().eq("Alex")))
                                             .select(bookTable.fetch(fetcher2))
                                             .execute();
        logger.info("booksByFetcher : {}", booksByFetcher);
        // If you want the `authors` in the query result to also only include data where `firstName` is "Alex", you need to use the Fetcher's feature: property filters.
        List<Book> booksByFieldFilter = sqlClient.createQuery(bookTable)
                                                 .where(bookTable.authors(author -> author.firstName().eq("Alex")))
                                                 .select(bookTable.fetch(
                                                         BookFetcher.$.allScalarFields()
                                                                      .bookStore(BookStoreFetcher.$.name())
                                                                      .authors(AuthorFetcher.$.firstName().lastName(),
                                                                              it -> it.filter(
                                                                                      // Don't forget `args.where()`
                                                                                      args -> args.where(args.getTable().firstName().eq("Alex"))
                                                                              )
                                                                      )

                                                 ))
                                                 .execute();
        logger.info("booksByFieldFilter : {}", booksByFieldFilter);
    }

    /**
     * Demonstrates multi-table deletion using dissociation modes.
     */
    private void complexDelete() {
        // For multi-table deletion, Jimmer provides 5 dissociation modes for associated objects.
        // Note: Dissociation modes only work for reference associations based on foreign keys; they do not apply to collection associations based on middle tables.
        // Static configuration: Use the @OnDissociate annotation directly in the entity.
        // Dynamic configuration: Use the setDissociateAction() method in deleteCommand to override the static configuration in the entity.
        // Note: The entity type for deleteCommand can be arbitrary, but the parameter for setDissociateAction must be a reference association property based on a foreign key.
        // In the example below, deletion can be initiated from either BookStore or Book.
        try {
            // NONE: The default mode when no dissociation mode is specified. If there is no global configuration, it is equivalent to CHECK.
            // At this point, it is equivalent to this shorthand form.
            // sqlClient.deleteById(BookStore.class, 1);
            sqlClient.getEntities().deleteCommand(BookStore.class, 1).execute();
            // CHECK: If the current aggregate root object has any associated data, an exception is thrown to prevent deletion.
            sqlClient.getEntities()
                     .deleteCommand(BookStore.class, 1)
                     // The first parameter of this method must be a reference association property based on a foreign key.
                     .setDissociateAction(BookProps.BOOK_STORE, DissociateAction.CHECK)
                     // Changing it to BookStoreProps.BOOKS will cause an error. Even using BookStoreProps.BOOKS.unwrap() will only pass compilation but will throw an exception at runtime.
                     // .setDissociateAction(BookStoreProps.BOOKS.unwrap(), DissociateAction.CHECK)
                     .execute();
        } catch (SaveException.CannotDissociateTarget e) {
            logger.error("SaveException.CannotDissociateTarget: {}", e.getMessage(), e);
        }
        // LAX: Jimmer itself does nothing; cascade deletion is controlled by the database. This only works for fake foreign keys; in other scenarios, it is equivalent to CHECK.
        sqlClient.getEntities()
                 .deleteCommand(BookStore.class, 1)
                 .setDissociateAction(BookProps.BOOK_STORE, DissociateAction.LAX)
                 .execute();
        // SET_NULL: Sets the foreign key of the associated object to NULL, then deletes the aggregate root object.
        // Note that this scenario requires that the reference association property must be nullable, and the foreign key in the database must also be nullable.
        sqlClient.getEntities()
                 .deleteCommand(BookStore.class, 1)
                 // Sets the `store_id` of the `book` table to null. This requires the foreign key in the database to be nullable, and the `bookStore` property in the entity to also be nullable.
                 .setDissociateAction(BookProps.BOOK_STORE, DissociateAction.SET_NULL)
                 .execute();
        // DELETE: Deletes the aggregate root object and also deletes the associated objects.
        sqlClient.getEntities()
                 .deleteCommand(BookStore.class, 1)
                 .setDissociateAction(BookProps.BOOK_STORE, DissociateAction.DELETE)
                 .execute();
    }
}
