package com.tokgoronin.model;

import org.babyfish.jimmer.Immutable;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Immutable
public interface TreeNode {
    String name();

    @Nullable
    TreeNode parent();

    List<TreeNode> children();
}
