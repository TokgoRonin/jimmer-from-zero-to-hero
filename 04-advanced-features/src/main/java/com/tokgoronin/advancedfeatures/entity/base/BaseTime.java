package com.tokgoronin.advancedfeatures.entity.base;

import org.babyfish.jimmer.sql.MappedSuperclass;

import java.time.LocalDateTime;

// Extract common properties to @MappedSuperclass
@MappedSuperclass
public interface BaseTime {
    LocalDateTime createdTime();

    LocalDateTime modifiedTime();
}
