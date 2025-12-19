package com.tokgoronin.advancedfeatures.naming_strategy;

import org.babyfish.jimmer.meta.ImmutableType;
import org.babyfish.jimmer.sql.runtime.DefaultDatabaseNamingStrategy;

public class PrefixedDatabaseNamingStrategy extends DefaultDatabaseNamingStrategy {

    private final boolean lowercase;

    public PrefixedDatabaseNamingStrategy(boolean lowercase) {
        super(lowercase);
        this.lowercase = lowercase;
    }

    @Override
    public String tableName(ImmutableType type) {
        String prefix = lowercase ? "t_" : "T_";
        return prefix + super.tableName(type);
    }
}
