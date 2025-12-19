package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.*;

import java.time.LocalDateTime;
import java.util.List;

// Given the entity type is Book, what is the database table name derived via tableName()?
@Entity
public interface Book {

    @Id
    // Given the ID generation strategy uses a database sequence, what is the sequence name derived via sequenceName()?
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    // Given the property is name, what is the column name derived via columnName()?
    @Key
    String name();

    // Given the property is edition, what is the column name derived via columnName()?
    @Key
    int edition();

    // Given the property is price, what is the column name derived via columnName()?
    double price();

    // Given the property is tenant, what is the column name derived via columnName()?
    String tenant();

    // Given the property is createdTime, what is the column name derived via columnName()?
    LocalDateTime createdTime();

    // Given the property is modifiedTime, what is the column name derived via columnName()?
    LocalDateTime modifiedTime();

    // Given this is a reference association property based on a foreign key, what is the foreign key column name derived via foreignKeyColumnName()?
    @ManyToOne
    @JoinColumn(name = "store_id")
    BookStore bookStore();

    // Given this is a collection association property based on a middle table
    // 1. What is the middle table name derived via middleTableName()?
    // 2. What is the foreign key column name in the middle table pointing to the current table, derived via middleTableBackRefColumnName()?
    // 3. What is the foreign key column name in the middle table pointing to the target table, derived via middleTableTargetRefColumnName()?
    @ManyToMany
    @JoinTable(name = "book_author_mapping")
    List<Author> authors();
}
