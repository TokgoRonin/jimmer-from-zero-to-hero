package com.tokgoronin.entity.resolvers;

import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.TransientResolver;
import org.babyfish.jimmer.sql.di.TransientResolverProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;

public class JdbcClientTransientResolverProvider implements TransientResolverProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcClientTransientResolverProvider.class);

    private final JdbcClient jdbcClient;

    public JdbcClientTransientResolverProvider(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public TransientResolver<?, ?> get(Class<TransientResolver<?, ?>> type, JSqlClient sqlClient) throws Exception {

        try {
            // Attempt to use the no-argument constructor.
            return type.getConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            LOGGER.warn("Failed to create instance using the no-argument constructor for type: {}", type.getName());
            // Ignore exception and try the next constructor.
        }

        try {
            // Attempt to use the JSqlClient constructor.
            return type.getConstructor(JSqlClient.class).newInstance(sqlClient);
        } catch (NoSuchMethodException e) {
            LOGGER.warn("Failed to create instance using the JSqlClient constructor for type: {}", type.getName());
            // Ignore exception and try the next constructor.
        }

        try {
            // Attempt to use the JdbcClient constructor.
            return type.getConstructor(JdbcClient.class).newInstance(jdbcClient);
        } catch (NoSuchMethodException e) {
            LOGGER.warn("Failed to create instance using the JdbcClient constructor for type: {}", type.getName());
            // All attempts failed.
        }

        throw new IllegalArgumentException(
                "The resolve type \"" +
                type.getName() +
                "\", it is not managed by IOC framework, but does not support default constructor or " +
                "constructor accepts SqlClient or JdbcClient"
        );
    }

}
