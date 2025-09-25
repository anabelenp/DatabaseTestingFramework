package com.testing.framework;

import org.testng.annotations.Test;
import org.testng.Assert;

public class ParallelExecutionTest extends BaseDbTest {

    @Override
    protected DatabaseType getDatabaseType() {
        return DatabaseType.POSTGRESQL;
    }

    @Override
    protected String getTestDataPath() {
        return "test-data/users.xml";
    }

    @Test(threadPoolSize = 3, invocationCount = 5)
    public void testConcurrentUserCreation() throws Exception {
        UserDao userDao = new UserDao(connection);
        String threadName = Thread.currentThread().getName();
        
        User user = new User("User-" + threadName, threadName + "@example.com");
        User created = userDao.create(user);
        
        Assert.assertNotNull(created.getId());
        Assert.assertTrue(created.getName().contains(threadName));
    }

    @Test(dependsOnMethods = "testConcurrentUserCreation")
    public void testDataConsistencyAfterParallelExecution() throws Exception {
        UserDao userDao = new UserDao(connection);
        
        // Verify all users were created properly
        var users = userDao.findAll();
        Assert.assertTrue(users.size() >= 2, "Should have multiple users from parallel execution");
    }
}