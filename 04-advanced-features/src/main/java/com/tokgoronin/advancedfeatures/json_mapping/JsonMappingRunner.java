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
import java.util.Map;

@Profile("json-mapping")
@Component
public class JsonMappingRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(JsonMappingRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Those two TreeNode have different descriptions.
        // Since filed-level JSON mapping is used with the Map type,
        // the description property of TreeNode will be exactly the same as the JSON in the description column of the database record,
        // without any extra JSON fields.
        TreeNode root = sqlClient.findById(TreeNode.class, 1);
        LOGGER.info("root = {}", root);
        TreeNode food = sqlClient.findById(TreeNode.class, 2);
        LOGGER.info("food = {}", food);

        Map<String, Object> description = Map.of(
                "type", "product",
                "tags", List.of("shoes", "business", "formal"),
                "brand", "Executive",
                "price", "199.98",
                "comfort_level", "high"
        );
        TreeNode shoes = TreeNodeDraft.$.produce(draft -> draft
                .setName("Shoes")
                .setParentId(18L)
                .setDescription(description)
        );
        TreeNode savedShoes = sqlClient.saveCommand(shoes).execute().getModifiedEntity();
        LOGGER.info("savedShoes = {}", savedShoes);
    }
}
