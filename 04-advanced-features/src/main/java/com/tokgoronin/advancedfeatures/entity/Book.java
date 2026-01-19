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

    @ManyToMany
    // @JoinSql("concatenation_string_contains(%alias.author_ids, %target_alias.id)")
    @JoinSql("%target_alias.id = ANY (string_to_array(%alias.author_ids, ',')::integer[])")
    List<Author> authors();

    String authorIds();
}
