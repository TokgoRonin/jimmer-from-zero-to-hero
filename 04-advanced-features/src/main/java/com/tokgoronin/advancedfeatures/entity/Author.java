package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import org.babyfish.jimmer.sql.*;

/**
 * Use the {@code @KeyUniqueConstraint} annotation to inform Jimmer that it can use the database's native UPSERT functionality.
 */
@KeyUniqueConstraint
@Entity
public interface Author extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String firstName();

    @Key
    String lastName();

    Gender gender();

}
