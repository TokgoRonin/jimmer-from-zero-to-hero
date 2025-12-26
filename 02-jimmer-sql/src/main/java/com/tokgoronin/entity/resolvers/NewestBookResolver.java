package com.tokgoronin.entity.resolvers;

import org.babyfish.jimmer.sql.TransientResolver;
import org.babyfish.jimmer.sql.ast.tuple.Tuple2;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class NewestBookResolver implements TransientResolver<Integer, List<Integer>> {

    private final JdbcClient jdbcClient;

    public NewestBookResolver(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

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
