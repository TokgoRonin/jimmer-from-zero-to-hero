package com.tokgoronin.advancedfeatures.entity;

import com.tokgoronin.advancedfeatures.entity.base.BaseTime;
import com.tokgoronin.advancedfeatures.json_mapping.TreeNodeDescriptionDTO;
import org.babyfish.jimmer.sql.*;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * In most databases, {@code null} is not equal to itself.
 * <p>
 * When a unique constraint includes a column that can be nullable, it means that even if two records have identical values for all other columns,
 * the database will still treat them as different records because {@code null} is not equal to itself.
 * Consequently, when using database-level UPSERT, it will always result in an INSERT, which is not what we expect.
 * </p>
 * <p>
 * Some databases allow changing this behavior regarding {@code null} equality. For example, PostgreSQL allows adding {@code NULLS NOT DISTINCT} to a unique constraint.
 * This way, PostgreSQL will treat them as the same record, enabling the UPSERT operation to function as expected.
 * </p>
 * <p>
 * By using the {@code @KeyUniqueConstraint} annotation with {@code isNullNotDistinct = true} on the Entity, Jimmer will use database-level UPSERT.
 * Otherwise, Jimmer will default to using {@code SELECT} first, followed by {@code INSERT} or {@code UPDATE}.
 * </p>
 */
@KeyUniqueConstraint(isNullNotDistinct = true)
@Entity
public interface TreeNode extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "node_id")
    // This configuration automatically converts the long type to String during serialization
    // @JsonSerialize(using = ToStringSerializer.class)
    // @JsonConverter(LongToStringConverter.class)
    long id();

    // @JsonConverter can perform any operation during JSON serialization and deserialization, not just Long-to-String conversion.
    // @JsonConverter(MaskConverter.class)
    @Key
    String name();

    // For field-level JSON mapping, simply add the @Serialized annotation to this property.
    // This approach can handle any type other than Java's Object type or Kotlin's Any type; typically, Map or List is used.
    // @Serialized
    // Map<String, Object> description();

    /**
     * Since a serializer has been configured specifically for TreeNodeProps.DESCRIPTION using:
     * <pre>
     * {@code setSerializedPropObjectMapper(TreeNodeProps.DESCRIPTION, descriptionObjectMapper)}
     * </pre>
     * This property must be annotated with @Serialized, even if the TreeNodeDescriptionDTO class is already annotated;
     * otherwise, an exception will be thrown at runtime.
     */
    @Serialized
    TreeNodeDescriptionDTO description();

    @Key
    @Nullable
    @ManyToOne
    TreeNode parent();

    @OneToMany(mappedBy = "parent")
    List<TreeNode> children();
}
