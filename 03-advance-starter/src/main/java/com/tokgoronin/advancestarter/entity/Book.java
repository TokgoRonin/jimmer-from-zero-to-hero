package com.tokgoronin.advancestarter.entity;

import org.babyfish.jimmer.sql.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents the "Book" entity, mapped to the corresponding database table.
 */
@Entity
public interface Book {

    /**
     * The primary key for the Book entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    /**
     * The name of the book. Part of a composite business key with 'edition'.
     */
    @Key
    String name();

    /**
     * The edition number of the book. Part of a composite business key with 'name'.
     */
    @Key
    int edition();

    /**
     * The price of the book.
     */
    double price();

    /**
     * The tenant identifier, used for multi-tenancy.
     */
    String tenant();


    /**
     * The timestamp when the record was created.
     */
    LocalDateTime createdTime();

    /**
     * The timestamp when the record was last modified.
     */
    LocalDateTime modifiedTime();

    /*
     * Note: The `bookStore` association already maps to the foreign key column.
     * Therefore, this scalar property (`storeId`) cannot coexist, as it would cause
     * Jimmer to report an error: "Multiple properties are mapped to the same database column".
     */
    // int storeId();

    /**
     * <p>A many-to-one association to the {@link BookStore} entity.</p>
     *
     * <p><b>Owning Side vs. Inverse Side (Foreign Key-based Associations):</b></p>
     * <ul>
     *     <li>For foreign key-based associations like {@code @ManyToOne} or {@code @OneToOne},
     *     the entity that contains the foreign key column is the <b>owning side</b>.</li>
     *     <li>The other side is the <b>inverse side</b>, which must use the {@code mappedBy} attribute
     *     to reference the property on the owning side.</li>
     * </ul>
     *
     * <p><b>Annotation Usage:</b></p>
     * <ul>
     *     <li>{@code @JoinColumn}: Jimmer infers the foreign key column as {@code book_store_id}
     *     based on the property name. Since the actual column is {@code store_id}, we specify it manually.
     *     Note the distinction from {@code @Column}, which applies to scalar properties, while
     *     {@code @JoinColumn} applies to reference associations.</li>
     * </ul>
     */
    @ManyToOne
    @JoinColumn(name = "store_id")
    @OnDissociate(DissociateAction.DELETE)
    BookStore bookStore();

    /**
     * <p>A many-to-many association to the {@link Author} entity.</p>
     *
     * <p><b>Owning Side vs. Inverse Side (Join Table-based Associations):</b></p>
     * <ul>
     *     <li>For associations using a join table (like {@code @ManyToMany}), either side can be the owning side.
     *     This choice primarily affects the default name inferred for the join table, which follows the pattern:
     *     {@code <OWNING_TABLE>_<INVERSE_TABLE>_MAPPING}.</li>
     * </ul>
     *
     * <p><b>Annotation Usage:</b></p>
     * <ul>
     *     <li>{@code @JoinTable}: If the inferred join table name is incorrect, you can specify it manually.
     *     Here, we explicitly name it {@code book_author_mapping}.</li>
     * </ul>
     */
    @ManyToMany
    @JoinTable(name = "book_author_mapping")
    List<Author> authors();
}
