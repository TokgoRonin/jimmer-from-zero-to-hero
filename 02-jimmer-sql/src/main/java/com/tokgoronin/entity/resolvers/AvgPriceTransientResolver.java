package com.tokgoronin.entity.resolvers;

import com.tokgoronin.entity.BookTable;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.TransientResolver;
import org.babyfish.jimmer.sql.ast.tuple.Tuple2;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class AvgPriceTransientResolver implements TransientResolver<Integer, Double> {

    private final JSqlClient sqlClient;

    public AvgPriceTransientResolver(JSqlClient sqlClient) {
        this.sqlClient = sqlClient;
    }

    @Override
    public Map<Integer, Double> resolve(Collection<Integer> ids) {
        BookTable table = BookTable.$;
        List<Tuple2<Integer, Double>> res = sqlClient
                .createQuery(table)
                .where(table.bookStoreId().in(ids))
                .groupBy(table.bookStoreId())
                .select(table.bookStoreId(), table.price().avg())
                .execute();
        return Tuple2.toMap(res);
    }

    @Override
    public Double getDefaultValue() {
        return 0D;
    }
}
