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

// The two generic types of TransientResolver<ID, V> mean:
// ID: The data type of the ID property of the entity that uses this TransientResolver.
//     In this example, AvgPriceTransientResolver is used by the BookStore entity, and the data type of the id in BookStore is int.
//     However, in Java, generics cannot be primitive types and must be wrapper types, so here it is Integer.
// V: The data type of the return value of this calculated property.
//    In this example, the data type of the complex calculated property avgPrice in BookStore is double, so here it is Double.
@Profile("complex-calculation")
@Component
public class AvgPriceTransientResolver implements TransientResolver<Integer, Double> {

    @Resource
    JSqlClient sqlClient;

    // Jimmer uses batch design to avoid the N+1 problem.
    // This Map<Integer, Double> represents: the avgPrice corresponding to each BookStore ID.
    @Override
    public Map<Integer, Double> resolve(Collection<Integer> ids) {
        BookTable table = BookTable.$;
        List<Tuple2<Integer, Double>> res = sqlClient
                .createQuery(table)
                .where(table.bookStoreId().in(ids))
                .groupBy(table.bookStoreId())
                .select(table.bookStoreId(), table.price().avg())
                .execute();
        // Use the utility method provided by Jimmer to quickly convert List<Tuple2<Integer, Double>> to Map<Integer, Double>.
        return Tuple2.toMap(res);
    }

}
