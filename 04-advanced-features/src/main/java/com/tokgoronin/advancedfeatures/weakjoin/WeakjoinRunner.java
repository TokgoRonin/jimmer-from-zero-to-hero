package com.tokgoronin.advancedfeatures.weakjoin;

import com.tokgoronin.advancedfeatures.entity.*;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.Predicate;
import org.babyfish.jimmer.sql.ast.tuple.Tuple2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Profile("weakjoin")
@Component
public class WeakjoinRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(WeakjoinRunner.class);

    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        BookTable bookTable = BookTable.$;
        AuthorTable authorTable = bookTable
                .asTableEx()
                .weakJoin(AuthorTable.class,
                        (b, a) -> Predicate.sql(
                                "%e = ANY(string_to_array(%e, ',')::int[])",
                                it -> it.expression(a.id()).expression(b.authorIds())
                        )
                );
        List<Tuple2<Book, Author>> res = sqlClient
                .createQuery(bookTable)
                .where(authorTable.firstName().eq("Alex"))
                .select(
                        bookTable.fetch(BookFetcher.$.name().edition().tenant().price()),
                        authorTable.fetch(AuthorFetcher.$.firstName().lastName())
                )
                .execute();
        LOGGER.info("res : {}", res);
    }
}
