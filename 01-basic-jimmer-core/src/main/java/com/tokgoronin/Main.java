package com.tokgoronin;

import com.tokgoronin.model.Book;
import com.tokgoronin.model.BookDraft;
import com.tokgoronin.model.Immutables;

public class Main {
    public static void main(String[] args) {
        howtoCreateAndModifyImmutableObject();
    }

    private static void howtoCreateAndModifyImmutableObject() {
        // There are two ways to create Jimmer immutable objects.
        // Method 1: Use the generated Draft type.
        // Each immutable interface has a corresponding generated type with a "Draft" suffix.
        Book book1 = BookDraft.$.produce(draft -> draft
                .setName("java")
                .setEdition(1)
                .setPrice(100)
                .setDescription("java for beginners")
        );
        // Method 2: Use the factory method in the 'Immutables' utility class.
        // This method is simply a convenient wrapper around the draft-based creation process.
        Book book2 = Immutables.createBook(draft -> draft
                .setName("java")
                .setEdition(1)
                .setPrice(100)
                .setDescription("java for beginners")
        );
        // Note: The toString() method of a Jimmer immutable object returns a JSON representation, not the traditional Java object format.
        System.out.println("book1 = " + book1);
        System.out.println("book2 = " + book2);

        // An overloaded version of the 'produce' method can be used to "modify" an immutable object.
        // Rather than "modifying" the existing object, this process actually creates a new immutable object based on the state of the original.
        // Only the properties explicitly set within the consumer lambda are changed; all other properties retain their values from the original object.
        Book book3 = BookDraft.$.produce(book1, draft -> draft.setPrice(88));
        Book book4 = Immutables.createBook(book2, draft -> draft.setPrice(99));
        System.out.println("book3 = " + book3);
        System.out.println("book4 = " + book4);
    }

}
