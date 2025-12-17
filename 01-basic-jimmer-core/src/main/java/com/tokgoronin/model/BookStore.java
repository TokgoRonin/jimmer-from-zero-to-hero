package com.tokgoronin.model;


import org.babyfish.jimmer.Immutable;
import org.babyfish.jimmer.sql.*;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.List;

@Immutable
public interface BookStore{
    String name();

    @Nullable
    String website();

    List<Book> books();
}
