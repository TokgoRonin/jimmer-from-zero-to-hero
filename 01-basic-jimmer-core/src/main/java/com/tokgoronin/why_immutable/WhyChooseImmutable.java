package com.tokgoronin.why_immutable;

import com.tokgoronin.model.*;
import org.babyfish.jimmer.CircularReferenceException;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class WhyChooseImmutable {

    public static void main(String[] args) {
        noCircularReferences();
    }

    public static void noCircularReferences() {
        try {
            TreeNode aggregateRoot = TreeNodeDraft.$
                    .produce(aggregateRootDraft -> aggregateRootDraft
                            .setName("Aggregate root")
                            .addIntoChildren(childDraft ->
                                    childDraft
                                            .setName("Child")
                                            // When a child object directly references its parent, creating a circular reference,
                                            // Jimmer proactively throws an exception at runtime, preventing potential OutOfMemoryError during serialization.
                                            .setParent(aggregateRootDraft)
                            )
                    );
        } catch (CircularReferenceException e) {
            e.printStackTrace();
        }
    }

    public static void threadSafe() {
        MutableBook mutableBook = new MutableBook();
        mutableBook.setName("My Book");
        mutableBook.setEdition(1);
        mutableBook.setPrice(100);
        mutableBook.setDescription("mutable book");

        Book immutableBook = BookDraft.$
                .produce(draft -> draft
                        .setName("Immutable Book")
                        .setEdition(1)
                        .setPrice(10)
                        .setDescription("immutable book")
                );

        // Modifying mutable objects in a multi-threaded environment can lead to data inconsistency.
        // To ensure thread safety with mutable objects,
        // additional synchronization mechanisms are necessary, which can degrade performance.
        new Thread(() -> {
            mutableBook.setPrice(200);
            System.out.println(mutableBook);
        }).start();
        // If this mutableBook is used again here, its properties may have been unexpectedly modified by the other thread.
        System.out.println(mutableBook);

        // Immutable objects are inherently thread-safe.
        new Thread(() -> {
            // Immutable objects do not expose any methods to modify their state,
            // eliminating the risk of concurrent modification issues.
            // immutableBook.setPrice();   // Compilation error, there is no such set method at all

            // To "modify" an immutable object, a new object must be created based on the old one.
            // The original object's state remains unaffected.
            Book newImmutableBook = BookDraft.$.produce(immutableBook, draft -> draft.setPrice(200));
            System.out.println(newImmutableBook);
        }).start();
        // The original immutableBook can be safely used in subsequent code without any side effects.
        System.out.println(immutableBook);
    }

    public static void immutableKey() {
        MutableBook mutableBook = new MutableBook();
        mutableBook.setPrice(100);
        // When used as a key in a Map, its hash code is computed.
        Map<MutableBook, Integer> mapOfMutableKey = Map.of(mutableBook, 100);
        // Modifying any of its properties will change its hash code.
        mutableBook.setPrice(200);
        // A new mutable object is created with the original property values.
        MutableBook mutableBook2 = new MutableBook();
        mutableBook2.setPrice(100);
        // Since the hash code has changed, the corresponding value cannot be retrieved from the map.
        Integer price1 = mapOfMutableKey.get(mutableBook2);
        System.out.println("price1 = " + price1);

        // This issue is avoided with immutable objects.
        Book immutableBook = BookDraft.$.produce(draft -> draft.setPrice(100));
        Map<Book, Integer> mapOfImmutableKey = Map.of(immutableBook, 100);
        // Because the state of an immutable object cannot be changed, its hash code remains constant, ensuring the stability of the Map key.
        // Any new object with the same state will have the same hash code, allowing for correct value retrieval.
        Book immutableBook2 = BookDraft.$.produce(draft -> draft.setPrice(100));
        Integer price2 = mapOfImmutableKey.get(immutableBook2);
        System.out.println("price2 = " + price2);
    }

    public static void lowMentalBurden() {
        MutableBook mutableBook = new MutableBook();
        // Omit n lines of code
        // With mutable objects, their state can be modified anywhere in the code.
        // This requires developers to trace the execution path to understand the object's current state, increasing cognitive load.
        double mutableBookPrice = mutableBook.getPrice();

        Book immutableBook = BookDraft.$.produce(draft -> draft.setPrice(100));
        // Omit n lines of code
        // Immutable objects do not have this problem, which reduces cognitive load and improves code readability.
        double immutableBookPrice = immutableBook.price();
    }

    public static void defectsOfTraditionalImmutableObjects() {
        // Creating and modifying a simple data structure.
        // language=json
        String json = """
                {
                  "name": "Root",
                  "children": [
                    {
                      "name": "Food",
                      "children": [
                        {
                          "name": "Drink",
                          "children": [
                            {
                              "name": "Cococala",
                              "children": [
                              ]
                            },
                            {
                              "name": "Fenta",
                              "children": [
                              ]
                            }
                          ]
                        }
                      ]
                    }
                  ]
                }
                """;
        TreeNodeRecord rootRecord = new TreeNodeRecord(
                "Root",
                List.of(
                        new TreeNodeRecord(
                                "Food",
                                List.of(
                                        new TreeNodeRecord(
                                                "Drink",
                                                List.of(new TreeNodeRecord("Cococola", Collections.emptyList()),
                                                        new TreeNodeRecord("Fenta", Collections.emptyList())
                                                )
                                        )
                                )
                        )
                )
        );
        System.out.println("rootRecord = " + rootRecord);
        // With traditional immutable objects, such as Java Records,
        // modifying a nested property requires recursively copying all objects in the path and overwriting the target property.
        // In this example, each level only has a 'name' property.
        // Imagine if there were dozens of properties.
        // This approach would have a disastrous impact on both readability and performance.
        TreeNodeRecord rootRecord2 = new TreeNodeRecord(
                rootRecord.name(),
                List.of(
                        new TreeNodeRecord(
                                rootRecord.children().getFirst().name(),
                                List.of(
                                        new TreeNodeRecord(
                                                rootRecord.children().getFirst().children().getFirst().name(),
                                                List.of(
                                                        new TreeNodeRecord("Cococola plus", Collections.emptyList()),
                                                        rootRecord.children().getFirst().children().getFirst().children().getLast()
                                                )
                                        )
                                )
                        )
                )
        );
        System.out.println("rootRecord2 = " + rootRecord2);

        TreeNode rootNode1 = TreeNodeDraft.$
                .produce(root -> root
                        .setName("Root")
                        .addIntoChildren(food -> food
                                .setName("Food")
                                .addIntoChildren(drink -> drink
                                        .setName("Drink")
                                        .addIntoChildren(cococala -> cococala.setName("Cococala"))
                                        .addIntoChildren(fenta -> fenta.setName("Fenta"))
                                )
                        )
                );
        System.out.println("rootNode1 = " + rootNode1);
        // With Jimmer, you don't need to manually copy all properties. You can focus on the properties you actually want to modify.
        // This results in simpler, more efficient, and more readable code.
        TreeNode rootNode2 = TreeNodeDraft.$
                .produce(rootNode1,
                        draft -> draft.children(false).getFirst() // Food
                                      .children(false).getFirst() // Drink
                                      .children(false).getFirst() // Cococola
                                      .setName("Cococola plus")
                );
        System.out.println("rootNode2 = " + rootNode2);
    }
}
