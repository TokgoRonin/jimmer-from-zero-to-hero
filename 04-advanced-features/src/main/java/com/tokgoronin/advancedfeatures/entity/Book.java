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

    // The @IdView annotation declares this as a view property.
    // View properties do not actually hold data themselves; instead, they use properties from their corresponding associated objects.
    // Jimmer automatically infers the name of the associated property for the view property:
    // When the view property type is not a collection type, the inference logic is removes the "Id" suffix.
    // For example, here, bookStoreId is inferred to correspond to bookStore.
    @IdView
    int bookStoreId();

    @ManyToMany
    List<Author> authors();

    // However, when the view property type is a collection type, such as the List type here,
    // the English plural forms are complex and have various suffixes and special forms.
    // Thus, it is not possible to simply remove the "Ids" suffix.
    // In this case, the name of the associated property must be manually specified.
    @IdView("authors")
    List<Integer> authorIds();
}
