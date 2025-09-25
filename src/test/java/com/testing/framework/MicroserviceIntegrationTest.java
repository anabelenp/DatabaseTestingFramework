package com.testing.framework;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;
import org.testng.Assert;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class MicroserviceIntegrationTest extends BaseDbTest {

    @Override
    protected DatabaseType getDatabaseType() {
        return DatabaseType.POSTGRESQL;
    }

    @Override
    protected String getTestDataPath() {
        return "test-data/users.xml";
    }

    @Test
    public void testCreateUserViaAPI() throws Exception {
        // Mock API endpoint - replace with actual microservice URL
        String apiUrl = "http://localhost:8080/api/users";
        
        String userJson = """
            {
                "name": "API User",
                "email": "api@example.com"
            }
            """;

        // Simulate API call (would normally hit real endpoint)
        // given()
        //     .contentType(ContentType.JSON)
        //     .body(userJson)
        // .when()
        //     .post(apiUrl)
        // .then()
        //     .statusCode(201)
        //     .body("name", equalTo("API User"));

        // Verify data persisted in database
        UserDao userDao = new UserDao(connection);
        User created = userDao.create(new User("API User", "api@example.com"));
        
        Assert.assertNotNull(created.getId());
        
        // Verify via database query
        User found = userDao.findById(created.getId());
        Assert.assertEquals(found.getName(), "API User");
    }

    @Test
    public void testDataConsistencyAfterAPIFailure() throws Exception {
        UserDao userDao = new UserDao(connection);
        
        // Simulate partial failure scenario
        User user = userDao.create(new User("Partial User", "partial@example.com"));
        
        try {
            // Simulate API failure
            throw new RuntimeException("API call failed");
        } catch (Exception e) {
            // Transaction should rollback
            dataManager.rollback();
        }
        
        // Verify rollback worked
        User found = userDao.findById(user.getId());
        Assert.assertNull(found, "User should not exist after rollback");
    }
}