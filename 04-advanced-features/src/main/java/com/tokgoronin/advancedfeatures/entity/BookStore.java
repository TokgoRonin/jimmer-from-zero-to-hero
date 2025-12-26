package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import com.tokgoronin.advancedfeatures.entity.resolvers.AvgPriceTransientResolver;
import com.tokgoronin.advancedfeatures.entity.resolvers.MostExpensiveBookResolver;
import com.tokgoronin.advancedfeatures.entity.resolvers.NewestBookResolver;
import org.babyfish.jimmer.sql.*;
import org.jspecify.annotations.Nullable;

import java.util.List;

@KeyUniqueConstraint
@Entity
public interface BookStore extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String name();

    @Nullable
    String website();

    @OneToMany(mappedBy = "bookStore")
    List<Book> books();

    // When the @Transient annotation is used alone, it simply indicates that this property does not exist in the database; it is not a complex calculated property.
    // Only when the @Transient annotation is paired with an implementation class of TransientResolver does it represent a complex calculated property.
    @Transient(AvgPriceTransientResolver.class)
    double avgPrice();

    @Nullable
    @Transient(MostExpensiveBookResolver.class)
    Book mostExpensiveBook();

    @Transient(NewestBookResolver.class)
    List<Book> newestBooks();
}
