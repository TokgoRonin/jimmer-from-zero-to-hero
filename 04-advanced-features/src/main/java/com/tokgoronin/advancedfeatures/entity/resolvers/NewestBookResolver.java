package com.tokgoronin.advancedfeatures.entity.resolvers;

import com.tokgoronin.advancedfeatures.entity.BookTable;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.TransientResolver;
import org.babyfish.jimmer.sql.ast.Expression;
import org.babyfish.jimmer.sql.ast.tuple.Tuple2;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

// The 'newestBooks' property in the 'BookStore' entity is of type List<Book>.
// Therefore, the second generic parameter of this TransientResolver is List<Integer>, 
// where Integer is the ID type of the 'Book' entity.
@Profile("complex-calculation")
@Component
public class NewestBookResolver implements TransientResolver<Integer, List<Integer>> {

    @Resource
    JSqlClient sqlClient;

    @Override
    public Map<Integer, List<Integer>> resolve(Collection<Integer> bookStoreIds) {
        BookTable table = BookTable.$;
        // Demonstrating the use of embedded native SQL to directly write PostgreSQL-specific syntax.
        List<Tuple2<Integer, Integer>> res = sqlClient
                .createQuery(table)
                .where(table.bookStoreId().in(bookStoreIds))
                .orderBy(table.bookStoreId().asc(), table.name().asc(), table.edition().desc())
                .select(
                        Expression.numeric().sql(
                                Integer.class,
                                "distinct on (%e, %e) %e",
                                it -> it.expression(table.bookStoreId())
                                        .expression(table.name())
                                        .expression(table.bookStoreId())),
                        table.id()
                )
                .execute();
        // You can directly use the following subquery approach; both achieve the same result.
        // List<Tuple2<Integer, Integer>> res = sqlClient
        //         .createQuery(table)
        //         .where(Expression.tuple(table.name(), table.edition()).in(
        //                 sqlClient.createSubQuery(table)
        //                          .where(table.bookStoreId().in(bookStoreIds))
        //                          .groupBy(table.name())
        //                          .select(table.name(), table.edition().max())
        //         ))
        //         .select(table.bookStoreId(), table.id())
        //         .execute();
        return Tuple2.toMultiMap(res);
    }

    @Override
    public List<Integer> getDefaultValue() {
        return Collections.emptyList();
    }
}
