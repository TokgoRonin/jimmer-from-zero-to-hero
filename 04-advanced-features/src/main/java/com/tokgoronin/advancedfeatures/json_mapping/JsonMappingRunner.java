package com.tokgoronin.advancedfeatures.json_mapping;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tokgoronin.advancedfeatures.entity.TreeNode;
import com.tokgoronin.advancedfeatures.entity.TreeNodeDraft;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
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
        query();
        save();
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
}
