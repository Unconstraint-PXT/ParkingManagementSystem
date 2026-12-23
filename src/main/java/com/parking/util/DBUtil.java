package com.parking.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;"
                    + "databaseName=停车场管理;"
                    + "encrypt=true;"
                    + "trustServerCertificate=true;";

    private static final String USER = "parking_app";

    private static final String PASSWORD = "123456";

    // 获取数据库连接
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}