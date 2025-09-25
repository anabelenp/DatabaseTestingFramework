package com.testing.framework;

import org.testng.annotations.Test;
import org.testng.Assert;
import java.util.List;

public class PostgreSQLUserTest extends BaseDbTest {

    @Override
    protected DatabaseType getDatabaseType() {
        return DatabaseType.POSTGRESQL;
    }

    @Override
    protected String getTestDataPath() {
        return "test-data/users.xml";
    }

    @Test
    public void testCreateUser() throws Exception {
        UserDao userDao = new UserDao(connection);
        User user = new User("John Doe", "john@example.com");
        
        User created = userDao.create(user);
        
        Assert.assertNotNull(created.getId());
        Assert.assertEquals(created.getName(), "John Doe");
        Assert.assertEquals(created.getEmail(), "john@example.com");
    }

    @Test
    public void testFindUser() throws Exception {
        UserDao userDao = new UserDao(connection);
        
        User found = userDao.findById(1L);
        
        Assert.assertNotNull(found);
        Assert.assertEquals(found.getName(), "Test User");
    }

    @Test
    public void testUpdateUser() throws Exception {
        UserDao userDao = new UserDao(connection);
        User user = userDao.findById(1L);
        
        user.setName("Updated Name");
        userDao.update(user);
        
        User updated = userDao.findById(1L);
        Assert.assertEquals(updated.getName(), "Updated Name");
    }

    @Test
    public void testDeleteUser() throws Exception {
        UserDao userDao = new UserDao(connection);
        
        userDao.delete(1L);
        
        User deleted = userDao.findById(1L);
        Assert.assertNull(deleted);
    }

    @Test
    public void testFindAllUsers() throws Exception {
        UserDao userDao = new UserDao(connection);
        
        List<User> users = userDao.findAll();
        
        Assert.assertTrue(users.size() >= 1);
    }
}