package com.tokgoronin.advancestarter.entity;

import org.babyfish.jimmer.sql.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "author")
public interface Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String firstName();

    @Key
    String lastName();

    String gender();

    LocalDateTime createdTime();

    LocalDateTime modifiedTime();

    @ManyToMany(mappedBy = "authors")
    List<Book> books();
}
