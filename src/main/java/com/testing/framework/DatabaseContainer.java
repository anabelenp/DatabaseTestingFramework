package com.testing.framework;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.containers.MongoDBContainer;
import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseContainer {
    private GenericContainer<?> container;
    private DatabaseType type;

    public DatabaseContainer(DatabaseType type) {
        this.type = type;
        this.container = createContainer(type);
    }

    private GenericContainer<?> createContainer(DatabaseType type) {
        return switch (type) {
            case POSTGRESQL -> new PostgreSQLContainer<>("postgres:15")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");
            case MYSQL -> new MySQLContainer<>("mysql:8.0")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");
            case MONGODB -> new MongoDBContainer("mongo:7.0");
        };
    }

    public void start() {
        container.start();
    }

    public void stop() {
        container.stop();
    }

    public String getJdbcUrl() {
        if (type == DatabaseType.POSTGRESQL) {
            return ((PostgreSQLContainer<?>) container).getJdbcUrl();
        } else if (type == DatabaseType.MYSQL) {
            return ((MySQLContainer<?>) container).getJdbcUrl();
        }
        throw new UnsupportedOperationException("JDBC URL not supported for " + type);
    }

    public String getConnectionString() {
        if (type == DatabaseType.MONGODB) {
            return ((MongoDBContainer) container).getConnectionString();
        }
        return getJdbcUrl();
    }

    public Connection getConnection() throws Exception {
        return DriverManager.getConnection(getJdbcUrl(), getUsername(), getPassword());
    }

    public String getUsername() {
        return type == DatabaseType.MONGODB ? null : "test";
    }

    public String getPassword() {
        return type == DatabaseType.MONGODB ? null : "test";
    }
}