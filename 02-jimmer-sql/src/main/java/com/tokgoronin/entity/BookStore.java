package com.tokgoronin.entity;

import com.tokgoronin.entity.resolvers.AvgPriceTransientResolver;
import com.tokgoronin.entity.resolvers.NewestBookResolver;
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

    @Transient(AvgPriceTransientResolver.class)
    double avgPrice();

    @Transient(NewestBookResolver.class)
    List<Book> newestBooks();
}
