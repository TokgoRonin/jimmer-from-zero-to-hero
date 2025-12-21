package com.tokgoronin.advancedfeatures.entity.base;

import org.babyfish.jimmer.sql.MappedSuperclass;

@MappedSuperclass
public interface BaseTenant {
    String tenant();
}
