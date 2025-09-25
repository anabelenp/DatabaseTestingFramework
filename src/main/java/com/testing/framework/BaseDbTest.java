package com.testing.framework;

import org.testng.annotations.*;
import java.sql.Connection;

public abstract class BaseDbTest {
    protected DatabaseContainer dbContainer;
    protected Connection connection;
    protected TestDataManager dataManager;

    protected abstract DatabaseType getDatabaseType();
    protected abstract String getTestDataPath();

    @BeforeClass
    public void setupDatabase() throws Exception {
        dbContainer = new DatabaseContainer(getDatabaseType());
        dbContainer.start();
        
        // Run migrations
        if (getDatabaseType() != DatabaseType.MONGODB) {
            FlywayMigrator.migrate(dbContainer.getJdbcUrl(), 
                                 dbContainer.getUsername(), 
                                 dbContainer.getPassword());
        }
        
        connection = dbContainer.getConnection();
        dataManager = new TestDataManager(connection);
        dataManager.enableTransactions();
    }

    @BeforeMethod
    public void setupTestData() throws Exception {
        if (getTestDataPath() != null) {
            dataManager.seedData(getTestDataPath());
        }
    }

    @AfterMethod
    public void cleanupTestData() throws Exception {
        dataManager.rollback();
    }

    @AfterClass
    public void teardownDatabase() throws Exception {
        if (dataManager != null) {
            dataManager.close();
        }
        if (connection != null) {
            connection.close();
        }
        if (dbContainer != null) {
            dbContainer.stop();
        }
    }
}