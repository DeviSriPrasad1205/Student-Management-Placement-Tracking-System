package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/gradpath_db";
    private static final String DB_USER = "root"; 
    private static final String DB_PASS = "root";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("JDBC Driver Registered."); 
        } catch (ClassNotFoundException e) {
            System.err.println("Error: MySQL JDBC Driver not found. Check your classpath.");
            e.printStackTrace();
            System.exit(1); 
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public static void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public static void close(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing statement: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public static void close(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing result set: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

   
    public static void main(String[] args) {
        Connection testConn = null;
        try {
            testConn = getConnection();
            if (testConn != null) {
                System.out.println("DB Connection Test: SUCCESS!");
            }
        } catch (SQLException e) {
            System.err.println("DB Connection Test: FAILED! Check console for details.");
            e.printStackTrace();
        } finally {
            close(testConn); 
        }
    }
}
