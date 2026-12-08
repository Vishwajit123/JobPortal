package com.jobportal.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL =
            "jdbc:oracle:thin:@//localhost:1521/XE";

    private static final String USERNAME = "system";
    private static final String PASSWORD = "admin";

    public static Connection getConnection(){
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            try {
                throw new SQLException(
                        "Oracle JDBC driver not found. Check ojdbc17.jar.",
                        e
                );
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }

        try {
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
