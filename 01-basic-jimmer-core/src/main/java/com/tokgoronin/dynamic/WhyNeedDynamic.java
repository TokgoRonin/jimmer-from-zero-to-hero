package com.tokgoronin.dynamic;

import com.tokgoronin.dynamic.model.AuthorRecord;
import com.tokgoronin.dynamic.model.BookRecord;
import com.tokgoronin.dynamic.model.BookStoreRecord;

import java.time.LocalDate;
import java.util.List;

public class WhyNeedDynamic {

    public static void main(String[] args) {

    }

    // Maintaining an excessive number of DTO types is challenging.
    public static void tooManyDtoTypeAreDifficultToMaintain() {
        // Assume this represents a real business scenario where data is queried from the database.
        // In this particular business case, all properties are required.
        BookRecord book1 = new BookRecord(
                "java",
                1,
                100,
                "java for beginners",
                new BookStoreRecord(
                        "some book store",
                        "some website",
                        null
                ),
                List.of(
                        new AuthorRecord("joe", "yor", "male", LocalDate.of(2000, 1, 1), null),
                        new AuthorRecord("jac", "mir", "female", LocalDate.of(2000, 1, 1), null)
                )
        );

        // In another business case, the Book's description, BookStore's website, and Author's birthday are not needed.
        // Without creating a new DTO type, many fields will be populated with null values.
        BookRecord book2 = new BookRecord(
                "java",
                1,
                100,
                null,
                new BookStoreRecord(
                        "some book store",
                        null,
                        null
                ),
                List.of(
                        new AuthorRecord("joe", "yor", "male", null, null),
                        new AuthorRecord("jac", "mir", "female", null, null)
                )
        );
        // As the system scales, the number of DTO types tends to proliferate, making them difficult to name and maintain.
        // These DTOs often represent subsets of attributes from a larger domain model. They share many similar properties but are not interchangeable.
        // When new requirements arise, modifying existing DTOs is often not feasible, leading to the creation of even more DTOs.
        // This results in a continuous expansion of DTO classes.
        // BookDto1 book = new BookDto1();
        // BookDto2 book = new BookDto2();
        // BookDto3 book = new BookDto2();
    }

    public static void ambiguityOfNULL() {
        String sql = "select * from tree_node where name = ? ";
        // Imagine using this DTO to receive query parameters.
        record TreeNodeDTO(String name, Integer parentId) {
        }
        // In the following two scenarios, the 'parentId' parameter received by the backend will be null, but their intended meanings are different.
        //
        // Scenario 1: Explicitly passing 'parentId=null' to query only the root node data.
        // GET: http://localhost:8080/tree_nodes?name=Food&parentId=null
        //
        // Scenario 2: Omitting the 'parentId' parameter to query data from all levels.
        // GET: http://localhost:8080/tree_nodes?name=Food
        TreeNodeDTO treeNodeDTO = new TreeNodeDTO("Food", null);

        // Both scenarios result in 'treeNodeDTO.parentId()' being null, making it difficult to distinguish between querying for root nodes and querying for all nodes.
        if (treeNodeDTO.parentId() == null) {
            // To query for root nodes:
            sql += "and parent_id is null";
            // To query for all levels, no additional condition is needed.
            // These two conflicting SQL generation strategies both fall into the same conditional branch due to the ambiguity of 'null'.
        }
    }
}
