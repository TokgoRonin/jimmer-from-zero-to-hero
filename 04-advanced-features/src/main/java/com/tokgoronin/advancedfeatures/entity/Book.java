package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
public interface Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String name();

    @Key
    int edition();

    double price();

    String tenant();

    LocalDateTime createdTime();

    LocalDateTime modifiedTime();

    @ManyToOne
    @JoinColumn(name = "store_id")
    BookStore bookStore();

    @ManyToMany
    @JoinTable(name = "book_author_mapping")
    List<Author> authors();
}
