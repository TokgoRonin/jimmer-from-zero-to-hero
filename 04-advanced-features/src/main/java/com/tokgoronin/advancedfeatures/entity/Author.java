package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import org.babyfish.jimmer.sql.*;

import java.util.List;

/**
 * Use the {@code @KeyUniqueConstraint} annotation to inform Jimmer that it can use the database's native UPSERT functionality.
 */
@KeyUniqueConstraint
@Entity
public interface Author extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    // There is no need to add @Embedded here; in fact, Jimmer does not have an @Embedded annotation.
    // Note that when using an embeddable property as a key, apply the @Key annotation here,
    // rather than inside the embeddable type.
    @Key
    FullName fullName();

    String gender();

    @ManyToMany(mappedBy = "authors")
    List<Book> books();
}
