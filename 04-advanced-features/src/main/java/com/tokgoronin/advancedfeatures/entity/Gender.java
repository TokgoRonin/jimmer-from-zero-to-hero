package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.EnumItem;
import org.babyfish.jimmer.sql.EnumType;

// EnumType.Strategy.NAME: Use the full name of the enum constant.
// EnumType.Strategy.ORDINAL: Use the ordinal value of the enum constant, starting from 0.
@EnumType(EnumType.Strategy.ORDINAL)
public enum Gender {

    // @EnumItem can override the strategy defined by @EnumType.
    @EnumItem(ordinal = 0)
    MALE,

    @EnumItem(ordinal = 1)
    FEMALE

}
