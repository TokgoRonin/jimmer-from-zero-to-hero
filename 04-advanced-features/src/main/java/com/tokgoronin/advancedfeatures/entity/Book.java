package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * If the name derived by the naming strategy is inconsistent with the name in the database,
 * you can manually specify the actual name using these annotations.
 * <p>
 * {@code @Table} is used to specify the table name.
 */
@Table(name = "t_book")
@Entity
public interface Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // @Column is used to specify the column name
    @Column(name = "id")
    int id();

    @Key
    String name();

    @Key
    int edition();

    double price();

    String tenant();

    LocalDateTime createdTime();

    LocalDateTime modifiedTime();

    // If the property name uses SQL reserved keyword, then you must use delimited identifiers.
    // For example: in the PostgreSQL database is ""
    @Column(name = "\"order\"")
    int order();

    @ManyToOne
    @JoinColumn(
            // Foreign key column name in the current table
            name = "store_id",
            // Primary key column name in the referenced table
            // Note: Jimmer only supports foreign keys pointing to primary keys, not other columns.
            // Therefore, only the primary key column name can be specified here.
            // Writing other column names will not cause compilation errors but will throw an exception at runtime.
            referencedColumnName = "id"
    )
    BookStore bookStore();

    @ManyToMany
    @JoinTable(
            // Name of the join table
            name = "book_author_mapping",
            // Foreign key column name pointing from the join table to the current table
            joinColumnName = "book_id",
            // Foreign key column name pointing from the join table to the referenced table
            inverseJoinColumnName = "author_id"
    )
    List<Author> authors();
}
