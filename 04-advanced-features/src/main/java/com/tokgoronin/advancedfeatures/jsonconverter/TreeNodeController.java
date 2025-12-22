package com.tokgoronin.advancedfeatures.jsonconverter;

import com.tokgoronin.advancedfeatures.entity.TreeNode;
import com.tokgoronin.advancedfeatures.entity.TreeNodeFetcher;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("json-converter")
@RestController
@RequestMapping("/tree-node")
public class TreeNodeController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TreeNodeController.class);

    @Resource
    JSqlClient sqlClient;

    @GetMapping("/{id}")
    public TreeNode getTreeNodeById(@PathVariable long id) {
        TreeNode treeNode = sqlClient.findById(TreeNodeFetcher.$.name(), id);
        LOGGER.info("get tree node by id: {}, tree node: {}", id, treeNode);
        return treeNode;
    }

}
