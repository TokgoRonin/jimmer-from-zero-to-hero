package com.tokgoronin.advancedfeatures.entity.resolvers;

import com.tokgoronin.advancedfeatures.entity.BookTable;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.TransientResolver;
import org.babyfish.jimmer.sql.ast.tuple.Tuple2;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

// Note that the data type of 'mostExpensiveBook' in 'BookStore' is 'Book'; 
// therefore, the second generic parameter of this TransientResolver is the 
// type of the 'id' property of the 'Book' entity.
@Profile("complex-calculation")
@Component
public class MostExpensiveBookResolver implements TransientResolver<Integer, Integer> {
    @Resource
    JSqlClient sqlClient;

    @Override
    public Map<Integer, Integer> resolve(Collection<Integer> bookStoreIds) {
        BookTable t1 = new BookTable();
        BookTable t2 = new BookTable();

        List<Tuple2<Integer, Integer>> list = sqlClient
                .createQuery(t1)
                .where(t1.bookStoreId().in(bookStoreIds))
                .where(t1.id().eq(
                        sqlClient.createSubQuery(t2)
                                 .where(t2.bookStoreId().eq(t1.bookStoreId()))
                                 .orderBy(t2.price().desc(), t2.id().asc())
                                 .select(t2.id())
                                 .limit(1)
                ))
                .select(t1.bookStoreId(), t1.id())
                .execute();
        return Tuple2.toMap(list);
    }
}
