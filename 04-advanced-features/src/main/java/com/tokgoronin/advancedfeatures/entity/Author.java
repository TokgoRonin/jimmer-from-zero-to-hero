package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import org.babyfish.jimmer.sql.*;

import java.util.List;

@Entity
public interface Author extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String firstName();

    @Key
    String lastName();

    String gender();

    @ManyToMany(mappedBy = "authors")
    List<Book> books();
}
