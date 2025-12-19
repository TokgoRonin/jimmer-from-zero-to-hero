package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.*;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.List;

@Entity
public interface BookStore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String name();

    @Nullable
    String website();

    LocalDateTime createdTime();

    LocalDateTime modifiedTime();

    @OneToMany(mappedBy = "bookStore")
    List<Book> books();
}
