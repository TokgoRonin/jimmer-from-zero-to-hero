package com.tokgoronin;

import com.tokgoronin.entity.BookStore;
import com.tokgoronin.entity.BookStoreFetcher;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.di.DefaultTransientResolverProvider;
import org.babyfish.jimmer.sql.dialect.PostgresDialect;
import org.babyfish.jimmer.sql.runtime.ConnectionManager;
import org.babyfish.jimmer.sql.runtime.Executor;
import org.babyfish.jimmer.sql.runtime.SqlFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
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
            // Create the SqlClient using a Builder. Java developers should use JSqlClient,
            // while Kotlin developers should use KSqlClient. The two cannot be mixed.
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
                    // This is default configure of JSqlClient
                    .setTransientResolverProvider(DefaultTransientResolverProvider.INSTANCE)
                    .build();

            // After the SqlClient is created, its usage is identical. Therefore, to simplify configuration, subsequent lessons will use the '03' Spring Boot module.
            // Author author = sqlClient.findById(Author.class, 1);
            // LOGGER.info("author = {}", author);

            BookStoreFetcher fetcher = BookStoreFetcher.$.name().avgPrice();
            BookStore bookStore = sqlClient.findById(fetcher, 1);
            LOGGER.info("bookStore = {}", bookStore);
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
