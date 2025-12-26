package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import org.babyfish.jimmer.Formula;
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

    @Key
    String firstName();

    @Key
    String lastName();

    Gender gender();

    @ManyToMany(mappedBy = "authors")
    List<Book> books();

    // There are two ways to define simple calculated properties.
    // 1. Java/Kotlin-based formula: 
    //      Use the @Formula annotation with dependencies. These dependencies are property names in this entity, 
    //      and the method must be a default method; you must implement the calculation logic yourself.
    @Formula(dependencies = {"firstName", "lastName"})
    default String fullNameByJava() {
        return firstName() + " " + lastName();
    }

    // 2. SQL-based formula: 
    //      Use @Formula annotation with SQL, this method must be abstract.
    @Formula(sql = "concat(%alias.first_name, ' ', %alias.last_name)")
    String fullNameBySQL();
}
