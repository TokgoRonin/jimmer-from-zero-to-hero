package com.tokgoronin.entity;

import org.babyfish.jimmer.sql.*;

import java.time.LocalDateTime;

/**
 * <p>The entity for an "Author", representing the {@code author} table in the database.</p>
 *
 * <p>By using the {@code @Entity} annotation, Jimmer will generate additional proxy types
 * for this interface, which are used for database SQL operations. For example:</p>
 * <ul>
 *     <li>{@code AuthorTable}</li>
 *     <li>{@code AuthorTableEx}</li>
 *     <li>{@code AuthorFetcher}</li>
 * </ul>
 */
@Entity
// Jimmer automatically infers the database table name from the interface name (e.g., Author -> AUTHOR).
// You can also use the @Table annotation to specify it manually, which is useful for irregular table names.
@Table(name = "author")
public interface Author {

    /**
     * The primary key ID.
     *
     * <p>Uses the {@code @Id} and {@code @GeneratedValue} annotations:</p>
     * <ul>
     *     <li>{@code @Id}: Declares this field as the entity's primary key.</li>
     *     <li>
     *         {@code @GeneratedValue}: Configures the primary key generation strategy.
     *         <ul>
     *             <li>{@code GenerationType.IDENTITY}: Relies on the database's auto-incrementing column,
     *             such as {@code SERIAL} in PostgreSQL or {@code AUTO_INCREMENT} in MySQL.</li>
     *             <li>{@code GenerationType.SEQUENCE}: Uses a database sequence.</li>
     *         </ul>
     *         <p>Jimmer automatically infers the sequence name from the database, but you can also specify it manually:</p>
     *         <p>{@code @GeneratedValue(strategy = GenerationType.IDENTITY, sequenceName = "author_id_seq")}</p>
     *     </li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    /**
     * The first name of the author.
     * <p>Uses the {@code @Key} annotation, indicating that this is a business key property.
     * A business key is an attribute or a set of attributes that uniquely identifies an entity
     * in a business context and has a specific business meaning.</p>
     */
    @Key
    String firstName();

    /**
     * The last name of the author.
     *
     * <p>Each {@code @Key} annotation belongs to a group (default if not specified). Each distinct group
     * represents a different business key. In theory, each key group corresponds to a unique
     * constraint in the database, although this is not enforced by Jimmer itself.</p>
     *
     * <p>This means that even if an entity has {@code @Key} annotations, the corresponding
     * unique constraint might not exist in the database schema.</p>
     *
     * <p>In this example, both the {@code firstName} and {@code lastName} properties are annotated
     * with {@code @Key} and belong to the same default group. This signifies that they form a
     * composite business key, meaning their combination must be unique. This typically
     * corresponds to a composite unique constraint in the database:</p>
     * <pre>{@code alter table public.author
     *     add constraint business_key_author unique (first_name, last_name);}
     * </pre>
     *
     * <p>If you need each {@code @Key} property to act as an individual business key, you must
     * assign them to different groups:</p>
     * <pre>{@code
     * @Key(group = "business_key_author_first_name")
     * String firstName();
     *
     * @Key(group = "business_key_author_last_name")
     * String lastName();
     * }</pre>
     *
     * <p>The group name can be any string, but it's recommended to use a distinct name.
     * Using the database's unique constraint name is often a good choice.</p>
     *
     * <p>In that case, the corresponding unique constraints in the database would be:</p>
     * <pre>
     * {@code
     * alter table public.author
     *      add constarint business_key_author_first_name unique (first_name);
     *
     * alter table public.author
     *      add constarint business_key_author_last_name unique (last_name);}
     * </pre>
     */
    @Key
    String lastName();

    /**
     * The gender of the author.
     * {@code @Column} annotation: Jimmer automatically infers the column name from the property name,
     * but you can also specify it manually using this annotation.
     */
    @Column(name = "gender")
    String gender();

    /**
     * The timestamp when the record was created.
     */
    LocalDateTime createdTime();

    /**
     * The timestamp when the record was last modified.
     */
    LocalDateTime modifiedTime();

}
