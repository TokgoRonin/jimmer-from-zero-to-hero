package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTenant;
import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import org.babyfish.jimmer.sql.*;
import org.jspecify.annotations.Nullable;

import java.util.List;

@KeyUniqueConstraint
@Entity
public interface Book extends BaseTime, BaseTenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String name();

    @Key
    int edition();

    double price();

    // In database design, when a fake foreign key is used (i.e., without a real constraint),
    // the corresponding column is typically defined as nullable.
    // Since there is no database-level constraint to enforce integrity,
    // it cannot be guaranteed that this foreign key column always points to existing data.
    // Therefore, when using ForeignKeyType.FAKE in Jimmer, the associated property must be marked as @Nullable.
    @Nullable
    // If you want to ensure that the bookStore is not null when saving a book, add this configuration.
    // Note that this only affects save operations, not queries.
    @ManyToOne(inputNotNull = true)
    @JoinColumn(name = "store_id", foreignKeyType = ForeignKeyType.FAKE)
    BookStore bookStore();

    @ManyToMany
    List<Author> authors();
}
