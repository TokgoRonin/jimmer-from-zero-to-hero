package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTenant;
import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import org.babyfish.jimmer.sql.*;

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

    @ManyToOne
    @JoinColumn(name = "store_id")
    BookStore bookStore();

    // Note that @JoinSql can only be used with @ManyToMany.
    @ManyToMany
    // Since the specific table alias in the generated SQL is unknown, Jimmer-provided placeholders are used here.
    // %alias: The alias of the current table, which is the alias of the 'book' table in this example.
    // %target_alias: The alias of the target table, which is the alias of the 'author' table in this example.
    // @JoinSql("concatenation_string_contains(%alias.author_ids, %target_alias.id)")
    @JoinSql("%target_alias.id = ANY (string_to_array(%alias.author_ids, ',')::integer[])")
    List<Author> authors();
}
