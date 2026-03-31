package utils;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DataConnect {
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL =
            "jdbc:mysql://localhost:3306/restaurant_db?createDatabaseIfNotExist=true"
                    + "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";
    private static Connection connection;

    private DataConnect() {
    }

    public static synchronized Connection openConnect() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName(DRIVER);
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                ensureSchema(connection);
            }
            return connection;
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Khong the ket noi den database restaurant_db.", e);
        }
    }

    private static void ensureSchema(Connection connection) throws SQLException {
        if (!columnExists(connection, "users", "phone")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE users ADD COLUMN phone VARCHAR(20) NULL");
            }
        }

        if (!columnExists(connection, "foods", "is_active")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE foods ADD COLUMN is_active TINYINT(1) NOT NULL DEFAULT 1");
            }
        }
    }

    private static boolean columnExists(Connection connection, String tableName, String columnName) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        try (ResultSet resultSet = metaData.getColumns(connection.getCatalog(), null, tableName, columnName)) {
            return resultSet.next();
        }
    }
}
