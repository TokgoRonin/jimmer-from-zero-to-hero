package com.tokgoronin.advancedfeatures.json_mapping;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tokgoronin.advancedfeatures.entity.TreeNode;
import com.tokgoronin.advancedfeatures.entity.TreeNodeDraft;
import com.tokgoronin.advancedfeatures.entity.TreeNodeFetcher;
import com.tokgoronin.advancedfeatures.entity.TreeNodeTable;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.Expression;
import org.babyfish.jimmer.sql.ast.Predicate;
import org.babyfish.jimmer.sql.ast.mutation.SaveMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Profile("json-mapping")
@Component
public class JsonMappingRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(JsonMappingRunner.class);

    @Resource
    ObjectMapper objectMapper;

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // query();
        // save();
        pitfalls();
    }

    /**
     * Scenario 1: Querying Data
     * <p>
     * Since the description property of the TreeNode entity has been changed to the TreeNodeDescriptionDTO type,
     * the description column in the tree_node table contains only a subset of the properties defined in TreeNodeDescriptionDTO.
     * Consequently, the properties not present in the JSON will be NULL in the query result.
     * </p>
     * <p>
     * Example: The root node's description in DB is {"icon": "home", "tags": ["root", "main"], ...}.
     * It lacks properties like status, brand, price, etc., which will be mapped as NULL in the DTO.
     * </p>
     */
    private void query() throws JsonProcessingException {
        LOGGER.info("================ Scenario 1: Querying Data ================");

        TreeNode root = sqlClient.findById(TreeNode.class, 1);

        // - With @JsonInclude(JsonInclude.Include.NON_NULL): NULL values are ignored in this log.
        // - With global Bean config serializationInclusion(JsonInclude.Include.NON_NULL): NULL values are still included in this log.
        LOGGER.info("root = {}", root);

        // - Both configurations work as expected here: NULL values are ignored.
        LOGGER.info("objectMapper.writeValueAsString(root) = {}", objectMapper.writeValueAsString(root));

        // Why the difference?
        // Direct object logging calls the entity's toString(), which uses ImmutableObjects.toString(this).
        // ImmutableObjects.toString() uses Jimmer's internal custom ObjectMapper (mapper.writeValueAsString()),
        // not the one injected from the Spring container. Thus, Spring configurations don't apply.
        // Dependency chain: jimmer-spring-boot-starter -> jimmer-sql -> jimmer-core.
        // ImmutableObjects is in jimmer-core, which implements core features like immutability and dynamism.
        // Dynamism relies on Jackson's customization, so jimmer-core uses a minimal internal ObjectMapper implementation.
        TreeNode food = sqlClient.findById(TreeNode.class, 2);
        LOGGER.info("food = {}", food);

        // However, the objectMapper.writeValueAsString() uses the ObjectMapper from the Spring container, so it works as expected.
        LOGGER.info("objectMapper.writeValueAsString(food) = {}", objectMapper.writeValueAsString(food));
    }

    /**
     * Scenario 2: Saving Data
     * <p>
     * When saving, unassigned properties in the DTO are initially NULL.
     * However, with @JsonInclude(JsonInclude.Include.NON_NULL), these NULL properties
     * will be ignored in the generated SQL (JSON string), resulting in a cleaner JSON storage.
     * </p>
     */
    private void save() {
        LOGGER.info("================ Scenario 2: Saving Data ================");

        TreeNodeDescriptionDTO description = new TreeNodeDescriptionDTO();
        description.setType("produce");
        description.setTags(List.of("shoes", "business", "formal"));
        description.setBrand("Executive");
        description.setPrice(199.98);
        description.setComfortLevel("high");

        TreeNode shoes = TreeNodeDraft.$.produce(draft -> draft
                .setName("Shoes")
                .setParentId(18L)
                .setDescription(description)
        );

        // If either of the two configuration methods is used, the generated SQL for the description field will not contain NULL fields.
        // If neither configuration is present, the description field in the SQL will contain JSON fields with NULL values.
        // You can also use the approach in the JsonMappingConfig class to customize serialization.
        TreeNode savedShoes = sqlClient.saveCommand(shoes).execute().getModifiedEntity();
        LOGGER.info("savedShoes = {}", savedShoes);
    }

    private void pitfalls() {
        // Pitfall 1: Jimmer's JSON mapping only provides "mapping" functionality and does not perform any other processing.
        // For example, it does not handle naming strategy conversion, null safety checks, etc.
        // Therefore, you need to:
        //      1. Ensure that property names in the DTO class exactly match the keys in the JSON column; otherwise, use Jackson annotations to control mapping.
        //      2. Use nullable types for all data types in the DTO class instead of primitive types to avoid zero-value ambiguity.
        TreeNodeDescriptionDTO dto = new TreeNodeDescriptionDTO();
        // Note that the property name is targetGender
        dto.setTargetGender("male");
        TreeNode dtoNode = TreeNodeDraft.$.produce(draft -> draft
                .setName("dto")
                .setParentId(null)
                .setDescription(dto)
        );
        // The executed SQL copies targetGender directly without converting it to target_gender using a naming strategy.
        sqlClient.saveCommand(dtoNode).setMode(SaveMode.INSERT_ONLY).execute();


        // Pitfall 2: Mutability issues
        // Jimmer entities are immutable, but the DTO types used for JSON mapping are mutable.
        TreeNodeFetcher fetcher = TreeNodeFetcher.$.name().description();
        TreeNode root = sqlClient.findById(fetcher, 1);
        LOGGER.info("root = {}", root);
        // We cannot directly modify other properties of TreeNode. For example, the following line of code will not compile:
        // root.setName("test");
        // If you want to modify properties of TreeNode, you must create a completely new object, for example:
        TreeNode treeNode = TreeNodeDraft.$.produce(root, draft -> draft.setName("test"));
        LOGGER.info("want save treeNode = {}", treeNode);
        // However, you can directly modify the properties of the DTO:
        // Imagine this description property is passed into another method and accidentally modified.
        // Note: Here we are getting and modifying the description property from the `root` object, not the `treeNode` object.
        // Even though we didn't create a new TreeNode object to hold this change after modifying the description property,
        // it will still affect the subsequent save code.
        TreeNodeDescriptionDTO description = root.description();
        description.setPrice(1000.0);
        // Fortunately, Jimmer entities use a stateless design, unlike JPA's stateful design.
        // Therefore, modifying this description will not cause an automatic SQL update to the database at the end of the transaction.
        // However, if this treeNode object is explicitly saved later, it will result in the unexpected modification of the description property.
        // For example, we originally intended to save the treeNode with only the name property modified,
        // but because the description was accidentally modified inside another method, the actual executed SQL will also update the description property.
        TreeNode savedTreeNode = sqlClient.saveCommand(treeNode)
                                          .setMode(SaveMode.UPDATE_ONLY)
                                          .execute()
                                          .getModifiedEntity();
        LOGGER.info("savedTreeNode = {}", savedTreeNode);

        // Pitfall 3: There are no native JSON functions in the DSL.
        // Therefore, apart from direct querying and saving, any operations on JSON columns require native SQL.
        // Example: Using a field in JSON as a query condition.
        // select node_id, name, description ->> 'type'
        // from tree_node t
        // where description ->> 'type' = 'root';
        TreeNodeTable table = TreeNodeTable.$;
        sqlClient.createQuery(table)
                 .where(Predicate.sql("%e ->> 'type' = %v",
                         it -> it.expression(table.description()).value("root")
                 ))
                 .select(table.id(),
                         table.name(),
                         Expression.string().sql("%e ->> 'type'",
                                 table.description()
                         )
                 )
                 .execute();
        // Example: Adding a version property to the description column of this record.
        // update tree_node
        // set description = description || '{"version": 2.0}'::jsonb
        // where node_id = 1
        sqlClient.createUpdate(table)
                 .set(table.description(),
                         Expression.any()
                                   .sql(TreeNodeDescriptionDTO.class,
                                           "%e || '{\"version\": 2.0}'::jsonb",
                                           it -> it.expression(table.description())
                                   )
                 )
                 .where(table.id().eq(1L))
                 .execute();
    }
}
