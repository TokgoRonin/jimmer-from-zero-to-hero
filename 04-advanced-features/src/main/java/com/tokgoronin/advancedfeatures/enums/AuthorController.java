package com.tokgoronin.advancedfeatures.enums;

import com.tokgoronin.advancedfeatures.entity.Author;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("enums")
@RestController
@RequestMapping("/authors")
public class AuthorController {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthorController.class);

    @Resource
    JSqlClient sqlClient;

    @PostMapping
    public Author save(@RequestBody Author author) {
        LOGGER.info("author: {}", author);
        return sqlClient.saveCommand(author).execute().getModifiedEntity();
    }
}
