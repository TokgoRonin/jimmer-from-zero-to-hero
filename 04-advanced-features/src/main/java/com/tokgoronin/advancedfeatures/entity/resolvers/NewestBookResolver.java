package com.tokgoronin.advancedfeatures.entity.resolvers;

import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.TransientResolver;
import org.babyfish.jimmer.sql.ast.tuple.Tuple2;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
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
    JdbcClient jdbcClient;

    // For many Java beginners, seeing 'SqlClient' used in all previous demonstrations
    // might lead them to believe that 'TransientResolver' is restricted to using 'SqlClient'.
    // In reality, 'TransientResolver' is an interface that defines behavior without prescribing a specific implementation.
    // You are not forced to use 'SqlClient' for calculation logic; you can use any method you prefer, such as 'JdbcClient'.
    // Furthermore, you can even use other data sources, such as retrieving data from Redis or even directly from files.
    @Override
    public Map<Integer, List<Integer>> resolve(Collection<Integer> bookStoreIds) {
        if (bookStoreIds.isEmpty()) {
            return Collections.emptyMap();
        }

        String sql = """
                SELECT DISTINCT ON (store_id, name) 
                    store_id, id 
                FROM book 
                WHERE store_id = ANY(:ids) 
                ORDER BY store_id, name, edition DESC
                """;
        List<Tuple2<Integer, Integer>> res = jdbcClient
                .sql(sql)
                .param("ids", bookStoreIds.toArray(Integer[]::new))
                .query((rs, rowNum) -> {
                    int storeId = rs.getInt("store_id");
                    int bookId = rs.getInt("id");
                    return new Tuple2<>(storeId, bookId);
                })
                .list();

        return Tuple2.toMultiMap(res);
    }

    @Override
    public List<Integer> getDefaultValue() {
        return Collections.emptyList();
    }
}
