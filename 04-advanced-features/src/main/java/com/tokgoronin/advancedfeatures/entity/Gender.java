package com.tokgoronin.advancedfeatures.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import org.babyfish.jimmer.sql.EnumItem;
import org.babyfish.jimmer.sql.EnumType;

// EnumType.Strategy.NAME: Use the full name of the enum constant.
// EnumType.Strategy.ORDINAL: Use the ordinal value of the enum constant, starting from 0.
@EnumType(EnumType.Strategy.NAME)
public enum Gender {

    // @EnumItem can override the strategy defined by @EnumType.
    @EnumItem(name = "M")
    MALE,

    @EnumItem(name = "F")
    FEMALE;

    // The @JsonValue annotation tells the Jackson framework to use this method during serialization.
    @JsonValue
    public String serialize() {
        return switch (this) {
            case MALE -> "M";
            case FEMALE -> "F";
        };
    }

    // The @JsonCreator annotation tells the Jackson framework to use this method during deserialization.
    @JsonCreator
    public static Gender deserialize(String gender) {
        return switch (gender) {
            case "M", "MALE", "0" -> Gender.MALE;
            case "F", "FEMALE", "1" -> Gender.FEMALE;
            default -> throw new IllegalArgumentException("Invalid gender: " + gender);
        };
    }
}
