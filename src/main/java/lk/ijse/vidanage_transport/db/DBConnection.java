package lk.ijse.vidanage_transport.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static final String DB_NAME = "vidanage_transport";
    public static final String DB_URL = "jdbc:mysql://localhost:3306/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Colombo";
    public static final String DB_USERNAME = "root";
    public static final String DB_PASSWORD = "Hesu1827@";

    private static DBConnection instance;
    private Connection conn;

    private DBConnection() throws SQLException {
        conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }

    public static synchronized DBConnection getInstance() throws SQLException {
        if (instance == null || instance.conn == null || instance.conn.isClosed() || !instance.conn.isValid(2)) {
            instance = new DBConnection();
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed() || !conn.isValid(2)) {
            conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
        }
        return conn;
    }

    public static synchronized void resetConnection() {
        if (instance != null && instance.conn != null) {
            try {
                if (!instance.conn.isClosed()) {
                    instance.conn.close();
                }
            } catch (SQLException ignored) {
            }
        }
        instance = null;
    }
}
