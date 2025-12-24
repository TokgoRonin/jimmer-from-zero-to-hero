package com.tokgoronin.advancedfeatures.json_mapping;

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
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Those two TreeNode have different descriptions.
        // Since the description property of the TreeNode entity has been changed to the TreeNodeDescriptionDTO type,
        // the following applies:
        // 1. The description column in the tree_node table contains only a subset of the properties defined in TreeNodeDescriptionDTO.
        // Consequently, the properties not present in the JSON will be NULL in the query result.
        // Taking this root node as an example, the description in the database is: {"icon": "home", "tags": ["root", "main"], "type": "root", "color": "#2E86AB"}
        // It only contains these properties: icon, tags, type, color.
        // However, the TreeNodeDescriptionDTO class has many other properties: status, brand, price, origin, style, comfortLevel, occasion, targetGender. These properties will be NULL.
        TreeNode root = sqlClient.findById(TreeNode.class, 1);
        LOGGER.info("root = {}", root);
        TreeNode food = sqlClient.findById(TreeNode.class, 2);
        LOGGER.info("food = {}", food);

        // 2. When saved, unassigned properties will also be NULL.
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
        TreeNode savedShoes = sqlClient.saveCommand(shoes).execute().getModifiedEntity();
        LOGGER.info("savedShoes = {}", savedShoes);
    }
}
