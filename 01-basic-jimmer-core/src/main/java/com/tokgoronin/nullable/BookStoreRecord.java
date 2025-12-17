package com.tokgoronin.nullable;


import java.time.LocalDate;
import java.util.List;

public record BookStoreRecord(
        String name,
        String website,
        List<BookRecord> books
) {
}

record BookRecord(
        String name,
        int edition,
        double price,
        String description,
        BookStoreRecord bookStore,
        List<AuthorRecord> authors
) {
}

record AuthorRecord(
        String firstName,
        String lastName,
        String gender,
        LocalDate birthday,
        List<BookRecord> books
) {
}
