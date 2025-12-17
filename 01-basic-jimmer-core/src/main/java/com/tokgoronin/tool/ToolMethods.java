package com.tokgoronin.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tokgoronin.model.Book;
import com.tokgoronin.model.BookDraft;
import com.tokgoronin.model.BookProps;
import org.babyfish.jimmer.DraftObjects;
import org.babyfish.jimmer.ImmutableObjects;
import org.babyfish.jimmer.UnloadedException;
import org.babyfish.jimmer.jackson.ImmutableModule;

public class ToolMethods {

    public static void main(String[] args) {
        forImmutableObjects();
        forDraftObjects();
    }

    public static void forImmutableObjects() {
        Book book = BookDraft.$.produce(draft -> draft
                .setName("java")
                .setEdition(1)
                // .setPrice(100)
                .setDescription(null)
        );
        // Accessing an unloaded property directly will throw an UnloadedException.
        try {
            double price = book.price();
        } catch (UnloadedException e) {
            e.printStackTrace();
        }

        // If you are unsure whether a property has been loaded, you can use the ImmutableObjects.isLoaded() method to check.
        boolean isNameLoaded = ImmutableObjects.isLoaded(book, BookProps.NAME);
        boolean isPriceLoaded = ImmutableObjects.isLoaded(book, BookProps.PRICE);
        if (isNameLoaded) {
            System.out.println("book.name() = " + book.name());
        }
        if (isPriceLoaded) {
            System.out.println("book.price() = " + book.price());
        }
        // This is equivalent to calling book.name().
        // The use of ImmutableObjects.get() is generally discouraged, except in specific cases that require reflection.
        String name = ImmutableObjects.get(book, BookProps.NAME);
        System.out.println("name = " + name);

        // language = json
        String json = """
                {
                  "name": "java",
                  "edition": 1,
                  "price": 100
                }
                """;
        try {
            // You can use ImmutableObjects.fromString() to deserialize directly from a JSON string.
            // Note: This method uses Jimmer's internal ObjectMapper, which is not configurable.
            // It is suitable for simple use cases that do not require special customizations.
            Book bookFromJson = ImmutableObjects.fromString(Book.class, json);
            System.out.println("bookFromJson = " + bookFromJson);
            // In real-world projects, it is common to use an ObjectMapper provided by a framework like Spring, which allows for greater customization.
            // Assuming 'mapper' is an ObjectMapper injected by Spring:
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new ImmutableModule());
            Book bookFromCustomizedObjectMapper = mapper.readValue(json, Book.class);
            System.out.println("bookFromCustomizedObjectMapper = " + bookFromCustomizedObjectMapper);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public static void forDraftObjects() {
        // Setters
        Book book1 = BookDraft.$.produce(draft -> draft.setName("Java").setPrice(88));
        System.out.println("book1 = " + book1);

        // Use the unload() method to manually unload properties.
        Book book2 = BookDraft.$.produce(book1, draft -> DraftObjects.unload(draft, BookProps.PRICE));
        System.out.println("book2 = " + book2);

        try {
            // Note: The 'price' property of book2 has been unloaded, so accessing it will throw an UnloadedException.
            double price = book2.price();
        } catch (UnloadedException e) {
            e.printStackTrace();
        }
        // The show() and hide() methods only affect serialization behavior.
        // hide(): Hides the specified property during serialization.
        Book book3 = BookDraft.$.produce(book1, draft -> DraftObjects.hide(draft, BookProps.PRICE));
        System.out.println("book3 = " + book3);
        // However, the property is still accessible, unlike when using unload().
        double price = book3.price();
        System.out.println("price = " + price);
        // show(): Makes a previously hidden property visible again during serialization.
        Book book4 = BookDraft.$.produce(book3, draft -> DraftObjects.show(draft, BookProps.PRICE));
        System.out.println("book4 =" + book4);
    }
}
