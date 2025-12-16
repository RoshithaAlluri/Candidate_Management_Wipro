package com.wipro.candidate.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private static final String URL = "jdbc:mysql://localhost:3306/candidate-management-system-db";
    private static final String USERNAME = "root";
    
    // TODO: Put your actual MySQL password here
    private static final String PASSWORD = ""; 

    public static Connection getDBConn() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("Error: MySQL JDBC Driver not found. Add mysql-connector-j.jar to Build Path.");
        } catch (SQLException e) {
            System.err.println("Error: Connection Failed. Check URL, Username, or Password.");
            System.err.println(e.getMessage());
        }
        return con;
    }
}