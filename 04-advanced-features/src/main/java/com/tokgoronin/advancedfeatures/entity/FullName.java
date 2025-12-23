package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.Embeddable;

// Interfaces annotated with @Embeddable are not Entities; they cannot have ID properties, Key properties, or any association properties.
@Embeddable
public interface FullName {
    String firstName();

    String lastName();
}
