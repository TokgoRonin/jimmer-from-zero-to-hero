package com.tokgoronin;

import com.tokgoronin.entity.BookStore;
import com.tokgoronin.entity.BookStoreFetcher;
import com.tokgoronin.entity.resolvers.JdbcClientTransientResolverProvider;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.dialect.PostgresDialect;
import org.babyfish.jimmer.sql.runtime.ConnectionManager;
import org.babyfish.jimmer.sql.runtime.Executor;
import org.babyfish.jimmer.sql.runtime.SqlFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    private static final String JDBC_URL = "jdbc:postgresql://localhost:5432/jimmer_from_zero_to_hero?currentSchema=public";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "postgres";

    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        initDatabase();

        try (
                Connection connection = DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD)
        ) {
            DataSource dataSource = new DriverManagerDataSource(JDBC_URL, USERNAME, PASSWORD);
            JdbcClient jdbcClient = JdbcClient.create(dataSource);

            JSqlClient sqlClient = JSqlClient
                    .newBuilder()
                    // Step 1: Jimmer's design philosophy is to avoid strong coupling with any framework;
                    // therefore, it does not manage database connections itself.
                    // In this example, we use ConnectionManager.singleConnectionManager() to supply the connection.
                    // However, DO NOT use this in a real-world project, as it can quickly lead to connection pool exhaustion.
                    // In a Spring Boot project, we would typically use a managed DataSource.
                    .setConnectionManager(ConnectionManager.singleConnectionManager(connection))
                    // Step 2: Set the database dialect to ensure correct SQL statement generation.
                    // You can confirm all database dialects supported by Jimmer built-in by looking at the implementation class of org.babyfish.jimmer.sql.dialect.Dialect.
                    .setDialect(new PostgresDialect())
                    // The following are optional configurations.
                    // Log executed SQL statements to the console.
                    .setExecutor(Executor.log())
                    // Format the SQL logs for better readability.
                    .setSqlFormatter(SqlFormatter.PRETTY)
                    // Register a custom JdbcClientTransientResolverProvider
                    .setTransientResolverProvider(new JdbcClientTransientResolverProvider(jdbcClient))
                    .build();

            BookStoreFetcher fetcher1 = BookStoreFetcher.$.name().avgPrice();
            BookStore bookStore = sqlClient.findById(fetcher1, 1);
            LOGGER.info("bookStore = {}", bookStore);

            BookStoreFetcher fetcher2 = BookStoreFetcher.$.name().newestBooks();
            List<BookStore> bookStores = sqlClient.findByIds(fetcher2, List.of(1, 2, 3));
            LOGGER.info("bookStores = {}", bookStores);

        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public static void initDatabase() throws ClassNotFoundException {
        Class.forName("org.postgresql.Driver");
        try (
                Connection connection = DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
                Statement stmt = connection.createStatement()
        ) {
            System.out.println("Connection established. Initializing database...");

            System.out.println("Executing schema.sql...");
            executeSqlScript(stmt, "/schema.sql");
            System.out.println("Executed schema.sql successfully.");

            System.out.println("Executing data.sql...");
            executeSqlScript(stmt, "/data.sql");
            System.out.println("Executed data.sql successfully.");

            System.out.println("Database initialization complete.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void executeSqlScript(Statement stmt, String resourcePath) throws SQLException {
        InputStream in = Main.class.getResourceAsStream(resourcePath);
        if (in == null) {
            throw new IllegalStateException("Resource not found: " + resourcePath);
        }

        try (Scanner scanner = new Scanner(in, StandardCharsets.UTF_8).useDelimiter(";")) {
            while (scanner.hasNext()) {
                String sqlStatement = scanner.next().trim();
                if (!sqlStatement.isEmpty()) {
                    stmt.execute(sqlStatement);
                }
            }
        }
    }
}
