package com.tokgoronin.dynamic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.tokgoronin.model.*;
import org.babyfish.jimmer.DraftObjects;
import org.babyfish.jimmer.ImmutableObjects;
import org.babyfish.jimmer.UnloadedException;

import java.time.LocalDate;
import java.util.List;

public class WhatIsJimmerDynamic {

    public static void main(String[] args) {
        whatIsDynamic();
        // What they can do in a real project
        noNeedToCreateAdditionalDTOTypes();
        noAmbiguityOfNULL();
    }

    private static void whatIsDynamic() {
        // A complete immutable object with all properties populated
        Book bookWithAllProperties = BookDraft.$
                .produce(draft -> draft
                        .setName("Java")
                        .setEdition(1)
                        .setPrice(100)
                        .setDescription("learning java")
                );
        System.out.println("bookWithAllProperties = " + bookWithAllProperties);
        // An incomplete immutable object that only contains the 'name' property.
        // Other properties are unassigned and thus are in an "unloaded" state.
        Book bookWithOnlyName = BookDraft.$.produce(draft -> draft.setName("Java"));
        // Note: Unloaded properties are not included during serialization.
        System.out.println("bookWithOnlyName = " + bookWithOnlyName);


        // Accessing an unloaded property throws an UnloadedException.
        try {
            String description = bookWithOnlyName.description();
            System.out.println("description = " + description);
        } catch (UnloadedException e) {
            e.printStackTrace();
        }

        // You can use utility methods to check if a property has been loaded.
        if (ImmutableObjects.isLoaded(bookWithOnlyName, BookProps.DESCRIPTION)) {
            System.out.println("book2.description() = " + bookWithOnlyName.description());
        }
        // You can use utility methods to unload properties that are already loaded.
        Book bookWithoutName = BookDraft.$.produce(bookWithAllProperties, draft ->
                DraftObjects.unload(draft, BookProps.NAME)
        );
        System.out.println("bookWithoutName = " + bookWithoutName);


        // language=json
        String bookJsonWithoutDescription = """
                {
                  "name": "java",
                  "edition": 1,
                  "price": 100
                }
                """;
        // language=json
        String bookJsonWithDescriptionIsNull = """
                {
                  "name": "java",
                  "edition": 1,
                  "price": 100,
                  "description": null
                }
                """;
        try {
            // During deserialization, properties not present in the JSON will also be absent from the deserialized immutable object;
            // these properties will remain in an unloaded state.
            //
            // For example, since this JSON does not contain a `description` property,
            // the `description` property of the deserialized immutable object will be unloaded.
            Book bookWithoutDescription = ImmutableObjects.fromString(Book.class, bookJsonWithoutDescription);
            System.out.println("bookWithoutDescription = " + bookWithoutDescription);

            // This JSON contains a `description` property with a `null` value.
            // If the `description` property in the immutable type definition is nullable,
            // then the deserialized immutable object will have a `description` property with a `null` value.
            // Otherwise, the property will be ignored, as in the previous example.
            Book bookWithDescriptionIsNull = ImmutableObjects.fromString(Book.class, bookJsonWithDescriptionIsNull);
            System.out.println("bookJsonWithDescriptionIsNull = " + bookWithDescriptionIsNull);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static void noNeedToCreateAdditionalDTOTypes() {
        // This object has all its properties populated.
        Book bookWithAllProperties = BookDraft.$
                .produce(draft -> draft
                        .setName("java")
                        .setEdition(1)
                        .setPrice(100)
                        .setDescription("java for beginners")
                        .setBookStore(
                                BookStoreDraft.$.produce(bookStoreDraft -> bookStoreDraft
                                        .setName("MANNING").setWebsite(null)
                                )
                        )
                        .setAuthors(
                                List.of(
                                        AuthorDraft.$.produce(author -> author
                                                .setFirstName("Eve")
                                                .setLastName("Procello")
                                                .setGender("F")
                                                .setBirthday(LocalDate.of(1987, 1, 1))
                                        )
                                )
                        )
                );
        System.out.println("bookWithAllProperties = " + bookWithAllProperties);

        // This object does not have values assigned for the Book's description, BookStore's website, or the Author's gender and birthday.
        // However, its type is still 'Book'. This allows you to represent any subset of properties with the same 'Book' type,
        // eliminating the need to create separate DTO classes for each variation.
        Book bookWithoutSomeProperties = BookDraft.$
                .produce(draft -> draft
                        .setName("java")
                        .setEdition(1)
                        .setPrice(100)
                        .applyBookStore(store -> store.setName("MANNING"))
                        .addIntoAuthors(author -> author
                                .setFirstName("Eve")
                                .setLastName("Procello")
                        )
                );
        // Unloaded properties are ignored during serialization.
        System.out.println("bookWithoutSomeProperties = " + bookWithoutSomeProperties);

    }

    // Strictly distinguishing between unassigned and null-assigned properties eliminates ambiguity in handling NULL values.
    public static void noAmbiguityOfNULL() {
        TreeNode treeNode = TreeNodeDraft.$.produce(draft -> draft.setName("Food"));
        String sql = "select * from tree_node where name = ? ";

        // Because Jimmer strictly differentiates between null and unassigned values,
        // it's possible to distinguish between these two scenarios:
        // GET: http://localhost:8080/tree_nodes?name=Food&parentId=null
        // As long as the 'parentId' parameter is present in the request, its corresponding property will be considered loaded, regardless of its value.
        if (ImmutableObjects.isLoaded(treeNode, TreeNodeProps.PARENT)) {
            // In a traditional DTO, whether the client sends 'parentId=null' or omits the 'parentId' parameter entirely,
            // the corresponding field in the backend's DTO would typically be 'null'. This makes it impossible to differentiate between the two cases.
            // Jimmer, however, strictly distinguishes between a property being explicitly set to null and being absent, allowing for correct handling.
            if (treeNode.parent() == null) {
                sql += "and parent_id is null";
            } else {
                sql += "and parent_id = ?";
            }
        } else {
            // GET: http://localhost:8080/tree_nodes?name=Food
            // The 'parentId' property is unloaded, so no action is taken on it.
        }

    }

}
