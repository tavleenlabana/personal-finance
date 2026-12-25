package com.personalfinance.personal.finance.db;


import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Tavleen
 */
public class DBConnection {
    
    // Settings are read from db.properties so that no password lives in the code.
    private static final Properties config = loadConfig();
    private static final String connectionURL = config.getProperty("db.url",
            "jdbc:mysql://localhost:4408/expense_tracker");
    private static final String username = config.getProperty("db.username", "root");
    private static final String password = config.getProperty("db.password", "");

    private static Properties loadConfig() {
        Properties p = new Properties();
        Path file = Path.of("db.properties");
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                p.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read db.properties", e);
            }
        }
        return p;
    }
    
    private Connection connection = null;
    
    private static volatile DBConnection instance = null;
    
    private DBConnection() throws SQLException {
        if (!Files.exists(Path.of("db.properties"))) {
            throw new SQLException("db.properties not found in " + Path.of("").toAbsolutePath());
        }
        connection = DriverManager.getConnection(connectionURL, username, password);
    }
    
    public static DBConnection getInstance() throws SQLException {
        
        if(instance == null) {
            synchronized (DBConnection.class) {
                if(instance == null) {
                    instance = new DBConnection();
                }
            }
        }
        return instance;
    }
    
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(connectionURL, username, password);
        }
        return connection;
    }
    
    public void close() throws SQLException {
        if(connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
