package service;

import model.User;
import patterns.DatabaseConnector;

public class MockLoginService {

    private UserService userService;

    public MockLoginService() {
        userService = new UserService();

        // Initialize BigQuery connection (Singleton)
        DatabaseConnector.getInstance();
    }

    public User login(String email, String password) {
        return userService.validateLogin(email, password);
    }
}