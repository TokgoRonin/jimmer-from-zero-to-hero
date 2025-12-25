package com.tokgoronin.advancedfeatures.json_mapping;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.tokgoronin.advancedfeatures.entity.TreeNode;
import com.tokgoronin.advancedfeatures.entity.TreeNodeProps;
import org.babyfish.jimmer.jackson.ImmutableModule;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.runtime.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

@Profile("json-mapping")
@Configuration
public class SqlClientJsonConfig {

    @Bean
    Customizer customizer(Jackson2ObjectMapperBuilder objectMapperBuilder) {
        return builder -> {
            ObjectMapper defaultObjectMapper = objectMapperBuilder.build();
            ObjectMapper treeNodeObjectMapper = objectMapperBuilder.build();
            ObjectMapper descriptionObjectMapper = objectMapperBuilder.build();
            // descriptionObjectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            SimpleModule simpleModule = new SimpleModule();
            simpleModule.addSerializer(TreeNodeDescriptionDTO.class, new TreeNodeDescriptionDTOSerializer());
            descriptionObjectMapper.registerModule(simpleModule);

            // Note that these methods only affect serialization within SqlClient, i.e., they only affect the generated SQL.
            builder
                    // Default global level: All Jimmer entities will use this defaultObjectMapper for serialization
                    .setDefaultSerializedTypeObjectMapper(defaultObjectMapper)
                    // Entity level: Only the TreeNode entity will use this treeNodeObjectMapper for serialization
                    .setSerializedTypeObjectMapper(TreeNode.class, treeNodeObjectMapper)
                    // Property level: Only the description property of the TreeNode entity will use this propLevelObjectMapper for serialization.
                    // Note: This API requires the corresponding property to be field-level-JSON-mapping,
                    // meaning the @Serialized annotation must be added to the description property of the TreeNode entity,
                    // rather than to the TreeNodeDescriptionDTO class.
                    // Of course, you can add the @Serialized annotation to both the TreeNodeDescriptionDTO class and the description property of the TreeNode entity.
                    .setSerializedPropObjectMapper(TreeNodeProps.DESCRIPTION, descriptionObjectMapper);
            // Priority: prop level > entity level > global level
        };
    }

    public JSqlClient sqlClient() {
        ObjectMapper defaultObjectMapper = new ObjectMapper();
        ObjectMapper treeNodeObjectMapper = new ObjectMapper();
        ObjectMapper descriptionObjectMapper = new ObjectMapper();
        defaultObjectMapper.registerModule(new ImmutableModule());
        treeNodeObjectMapper.registerModule(new ImmutableModule());
        descriptionObjectMapper.registerModule(new ImmutableModule());

        return JSqlClient.newBuilder()
                         .setDefaultSerializedTypeObjectMapper(defaultObjectMapper)
                         .setSerializedTypeObjectMapper(TreeNode.class, treeNodeObjectMapper)
                         .setSerializedPropObjectMapper(TreeNodeProps.DESCRIPTION, descriptionObjectMapper)
                         .build();
    }
}
