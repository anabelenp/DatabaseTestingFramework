package com.testing.framework;

public enum DatabaseType {
    POSTGRESQL("org.postgresql.Driver", "postgresql"),
    MYSQL("com.mysql.cj.jdbc.Driver", "mysql"),
    MONGODB("mongodb", "mongodb");

    private final String driverClass;
    private final String urlPrefix;

    DatabaseType(String driverClass, String urlPrefix) {
        this.driverClass = driverClass;
        this.urlPrefix = urlPrefix;
    }

    public String getDriverClass() { return driverClass; }
    public String getUrlPrefix() { return urlPrefix; }
}