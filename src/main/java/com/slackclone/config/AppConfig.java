package com.slackclone.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.sql.Connection;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Properties;

public class AppConfig {

    private static HikariDataSource dataSource;
    private static Properties properties;

    static {
        // Load properties
        properties = new Properties();
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) { 
                System.err.println("Sorry, unable to find application.properties");
            } else {
                properties.load(input);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        // Initialize HikariCP Connection Pool
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(properties.getProperty("db.url"));
        config.setUsername(properties.getProperty("db.username"));
        config.setPassword(properties.getProperty("db.password"));
        config.setDriverClassName(properties.getProperty("db.driverClassName"));
        
        // Pool configurations based on properties
        config.setMaximumPoolSize(Integer.parseInt(properties.getProperty("hikari.maximumPoolSize", "20")));
        config.setMinimumIdle(Integer.parseInt(properties.getProperty("hikari.minimumIdle", "5")));
        
        // Recommended PostgreSQL configuration for connection pools
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        dataSource = new HikariDataSource(config);
    }

    private AppConfig() {}

    /**
     * Gets a connection from the HikariCP connection pool
     * @return Database connection
     * @throws SQLException On db error
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    
    /**
     * Closes the connection pool on app shutdown
     */
    public static void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    /**
     * Gets a specific property loaded from application.properties
     */
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
}

