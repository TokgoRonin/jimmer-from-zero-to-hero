package com.tokgoronin.model;

import org.babyfish.jimmer.Immutable;

@Immutable
public interface Book {
    String name();

    double price();

    int edition();

    String description();
}
