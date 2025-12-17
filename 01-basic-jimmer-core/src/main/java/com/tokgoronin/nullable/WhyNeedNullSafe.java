package com.tokgoronin.nullable;

import com.tokgoronin.model.BookStore;
import com.tokgoronin.model.BookStoreDraft;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class WhyNeedNullSafe {

    public static void main(String[] args) {
        AuthorRecord author = new AuthorRecord("Eve", "Procello", "F", LocalDate.of(1987, 1, 1), null);
        BookRecord book = new BookRecord("java", 1, 100, null, null, List.of(author));
        BookStoreRecord bookStore = new BookStoreRecord("MAINNING", null, List.of(book));

        // In traditional DTOs, there is no explicit null-safety mechanism.
        // The nullability of any given property is often ambiguous.
        // Consequently, developers must be constantly vigilant to avoid NullPointerExceptions (NPEs).
        // This often leads to defensive coding styles like the following:
        if (bookStore.books() != null) {
            if (bookStore.books().get(0).authors() != null) {
                LocalDate birthday = bookStore.books().get(0).authors().get(0).birthday();
                if (birthday != null) {
                    boolean isAdult = LocalDate.now().getYear() - birthday.getYear() > 18;
                    System.out.println("isAdult = " + isAdult);
                }
            }
        }
        // While 'Optional' can be used for chained calls to mitigate NPEs, it can make the code harder to read.
        int birthYear = Optional.ofNullable(bookStore.books())
                                .map(List::getFirst)
                                .map(BookRecord::authors)
                                .map(List::getFirst)
                                .map(AuthorRecord::birthday)
                                .map(LocalDate::getYear)
                                .orElse(0);
        boolean isAdult = LocalDate.now().getYear() - birthYear > 18;
        System.out.println("isAdult = " + isAdult);

        BookStore bookStoreByJimmer = BookStoreDraft.$.produce(draft -> draft
                // The 'name' property of BookStore is a non-nullable String. Attempting to set it to null will result in an IllegalArgumentException at runtime.
                // .setName(null)
                .setName("MAINNING")
                // The 'website' property is also a String, but it is annotated with @Nullable, making it a nullable property that can be explicitly set to null.
                .setWebsite(null)
                .addIntoBooks(b -> b
                        .setName("java")
                        .setEdition(1)
                        .setPrice(100)
                        .setDescription("java for beginners")
                        .addIntoAuthors(a -> a
                                .setFirstName("Eve")
                                .setLastName("Procello")
                                .setGender("F")
                                .setBirthday(LocalDate.of(1987, 1, 1))
                        )
                )
        );
        // Jimmer enforces strict nullability rules:
        // 1. Primitive types are always non-nullable.
        // 2. Wrapper types (e.g., Integer, Boolean) are always nullable.
        // 3. Other reference types are non-nullable by default, unless explicitly marked with an annotation named '@Nullable'. No matter which package the @Nullable annotation comes from, as long as its simple name is @Nullable, you can usually use: @org.jetbrains.annotations.Nullable or @org.jspecify.annotations.Nullable, Or any @Nullable annotation you like.
        // 
        // This strictness allows you to write the following code without worrying about unexpected NPEs.
        LocalDate birthday = bookStoreByJimmer.books().getFirst().authors().getFirst().birthday();
        // Only nullable properties (i.e., wrapper types or properties annotated with @Nullable) can potentially be null.
        // Modern IDEs will typically issue warnings for potential NPEs on these properties.
        // This allows you to focus only on the properties that can actually be null, instead of worrying about NPEs everywhere.
        // This significantly improves code safety, reduces cognitive load, and enhances readability.
        try {
            boolean someWebsite = bookStoreByJimmer.website().equals("some website");
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }

    }

}
