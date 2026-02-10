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

// The two generic parameters of TransientResolver<ID, V> are defined as follows:
// ID: The data type of the primary key for the entity using this TransientResolver.
//     In this example, AvgPriceTransientResolver is used by the BookStore entity.
//     Since the ID type in BookStore is 'int' and Java generics do not support 
//     primitive types, the wrapper type 'Integer' is used here.
// V:  The data type of the calculated property's return value.
//     In this example, the 'avgPrice' property in BookStore returns a 'double', 
//     leading to the use of 'Double' here.
@Profile("complex-calculation")
@Component
public class AvgPriceTransientResolver implements TransientResolver<Integer, Double> {

    @Resource
    JSqlClient sqlClient;

    // private final JSqlClient sqlClient;
    //
    // public AvgPriceTransientResolver(JSqlClient sqlClient) {
    //     this.sqlClient = sqlClient;
    // }

    // Jimmer utilizes batch processing logic to eliminate the N+1 select problem.
    // This Map<Integer, Double> maps each BookStore ID to its corresponding avgPrice.
    // Ensure this map contains all IDs from the 'ids' parameter;
    // otherwise, Jimmer will throw an IllegalArgumentException if it attempts to retrieve a result for a missing ID.
    @Override
    public Map<Integer, Double> resolve(Collection<Integer> ids) {
        BookTable table = BookTable.$;
        List<Tuple2<Integer, Double>> res = sqlClient
                .createQuery(table)
                .where(table.bookStoreId().in(ids))
                .groupBy(table.bookStoreId())
                .select(table.bookStoreId(), table.price().avg())
                .execute();
        // Leverage Jimmer's utility method to efficiently transform the 
        // List<Tuple2<Integer, Double>> result into a Map<Integer, Double>.
        Map<Integer, Double> map = Tuple2.toMap(res);
        // Default values can be handled manually like this.
        ids.forEach(id -> map.putIfAbsent(id, 0D));
        return map;
    }

    // A more concise approach is to implement this method.
    @Override
    public Double getDefaultValue() {
        return 0D;
    }
}
