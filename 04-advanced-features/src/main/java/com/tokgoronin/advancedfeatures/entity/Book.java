package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTenant;
import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import org.babyfish.jimmer.sql.*;

import java.util.List;

// PostgreSQL's native UPSERT `insert into ... on conflict (column1, column2, ...) do update ...` requires that all columns appearing in the ON CONFLICT clause must have a unique constraint.
// To simplify the approach of dynamically overwriting key properties, this annotation is commented out.
// @KeyUniqueConstraint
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

    @ManyToOne
    @JoinColumn(name = "store_id")
    BookStore bookStore();

    @ManyToMany
    List<Author> authors();
}
