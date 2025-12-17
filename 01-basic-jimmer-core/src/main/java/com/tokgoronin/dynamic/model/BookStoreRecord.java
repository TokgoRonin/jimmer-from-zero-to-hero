package com.tokgoronin.dynamic.model;

import java.util.List;

public record BookStoreRecord(
        String name,
        String website,
        List<BookRecord> books
) {
}
