package com.tokgoronin.entity;

import org.babyfish.jimmer.sql.*;

import java.time.LocalDateTime;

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

    // int storeId();

    LocalDateTime createdTime();

    LocalDateTime modifiedTime();

    @ManyToOne
    @JoinColumn(name = "store_id")
    BookStore bookStore();

    @IdView
    int bookStoreId();
}
