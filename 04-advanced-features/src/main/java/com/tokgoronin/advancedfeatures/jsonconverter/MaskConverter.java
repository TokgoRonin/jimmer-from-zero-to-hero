package com.tokgoronin.advancedfeatures.jsonconverter;

import org.babyfish.jimmer.jackson.Converter;
import org.jspecify.annotations.NonNull;

public class MaskConverter implements Converter<String, String> {
    @Override
    public @NonNull String output(@NonNull String value) {
        if (value.length() <= 2) {
            return value;
        }
        // Only need first and last letter, in the middle use 8 * replace
        return value.charAt(0) + "********" + value.charAt(value.length() - 1);
    }
}
