package com.testing.framework;

import org.dbunit.database.DatabaseConnection;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.operation.DatabaseOperation;
import java.sql.Connection;
import java.io.InputStream;

public class TestDataManager {
    private final Connection connection;
    private IDatabaseConnection dbUnitConnection;

    public TestDataManager(Connection connection) throws Exception {
        this.connection = connection;
        this.dbUnitConnection = new DatabaseConnection(connection);
    }

    public void seedData(String datasetPath) throws Exception {
        InputStream dataStream = getClass().getClassLoader().getResourceAsStream(datasetPath);
        IDataSet dataSet = new FlatXmlDataSetBuilder().build(dataStream);
        DatabaseOperation.CLEAN_INSERT.execute(dbUnitConnection, dataSet);
    }

    public void cleanData(String datasetPath) throws Exception {
        InputStream dataStream = getClass().getClassLoader().getResourceAsStream(datasetPath);
        IDataSet dataSet = new FlatXmlDataSetBuilder().build(dataStream);
        DatabaseOperation.DELETE_ALL.execute(dbUnitConnection, dataSet);
    }

    public void rollback() throws Exception {
        connection.rollback();
    }

    public void enableTransactions() throws Exception {
        connection.setAutoCommit(false);
    }

    public void close() throws Exception {
        if (dbUnitConnection != null) {
            dbUnitConnection.close();
        }
    }
}