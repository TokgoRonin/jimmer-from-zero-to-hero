package com.tokgoronin.dynamic.model;

import java.util.List;

public record BookRecord(
        String name,
        int edition,
        double price,
        String description,
        BookStoreRecord bookStore,
        List<AuthorRecord> authors
) {
}
