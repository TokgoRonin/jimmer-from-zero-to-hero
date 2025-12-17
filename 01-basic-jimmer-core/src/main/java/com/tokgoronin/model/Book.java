package com.tokgoronin.model;

import org.babyfish.jimmer.Immutable;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Immutable
public interface Book {
    String name();

    double price();

    int edition();

    @Nullable
    String description();

    BookStore bookStore();

    List<Author> authors();
}
