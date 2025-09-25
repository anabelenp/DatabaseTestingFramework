package com.testing.framework;

import org.testng.annotations.Test;
import org.testng.Assert;

public class MySQLUserTest extends BaseDbTest {

    @Override
    protected DatabaseType getDatabaseType() {
        return DatabaseType.MYSQL;
    }

    @Override
    protected String getTestDataPath() {
        return "test-data/users.xml";
    }

    @Test
    public void testMySQLConnection() throws Exception {
        UserDao userDao = new UserDao(connection);
        User user = new User("MySQL User", "mysql@example.com");
        
        User created = userDao.create(user);
        
        Assert.assertNotNull(created.getId());
        Assert.assertEquals(created.getName(), "MySQL User");
    }

    @Test
    public void testTransactionRollback() throws Exception {
        UserDao userDao = new UserDao(connection);
        
        // Create user
        User user = userDao.create(new User("Rollback Test", "rollback@example.com"));
        Long userId = user.getId();
        
        // Verify user exists
        User found = userDao.findById(userId);
        Assert.assertNotNull(found);
        
        // Rollback transaction
        dataManager.rollback();
        
        // User should not exist after rollback
        User afterRollback = userDao.findById(userId);
        Assert.assertNull(afterRollback);
    }
}