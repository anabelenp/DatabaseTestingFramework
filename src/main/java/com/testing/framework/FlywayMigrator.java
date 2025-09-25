package com.testing.framework;

import org.flywaydb.core.Flyway;

public class FlywayMigrator {
    
    public static void migrate(String jdbcUrl, String username, String password) {
        Flyway flyway = Flyway.configure()
                .dataSource(jdbcUrl, username, password)
                .locations("classpath:db/migration")
                .load();
        
        flyway.migrate();
    }
}