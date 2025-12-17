package com.tokgoronin.why_immutable;

import java.util.List;

public record TreeNodeRecord(String name, List<TreeNodeRecord> children) {
}
