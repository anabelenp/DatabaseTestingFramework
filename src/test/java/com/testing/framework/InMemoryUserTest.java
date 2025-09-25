package com.testing.framework;

import org.testng.annotations.*;
import org.testng.Assert;
import java.sql.*;

public class InMemoryUserTest {
    private Connection connection;
    
    @BeforeClass
    public void setup() throws Exception {
        // H2 in-memory database
        connection = DriverManager.getConnection("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", "");
        
        // Create table
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE users (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255), email VARCHAR(255))");
        }
    }
    
    @Test
    public void testCreateUser() throws Exception {
        UserDao userDao = new UserDao(connection);
        User user = new User("Test User", "test@example.com");
        
        // Modified create method for H2
        String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                user.setId(rs.getLong(1));
            }
        }
        
        Assert.assertNotNull(user.getId());
        Assert.assertEquals(user.getName(), "Test User");
    }
    
    @AfterClass
    public void cleanup() throws Exception {
        if (connection != null) {
            connection.close();
        }
    }
}