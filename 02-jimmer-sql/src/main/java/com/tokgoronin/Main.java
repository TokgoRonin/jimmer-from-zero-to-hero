package com.tokgoronin;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    private static final String JDBC_URL = "jdbc:postgresql://localhost:5432/jimmer_from_zero_to_hero?currentSchema=public";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "postgres";

    public static void main(String[] args) throws ClassNotFoundException {
        initDatabase();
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
