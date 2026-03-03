package com.smartshop.service;

import com.smartshop.dao.UserDAO;
import com.smartshop.entity.User;

public class UserServiceImpl implements IUserService {

    // Service layer depends on the DAO layer
    private UserDAO userDAO = new UserDAO();

    @Override
    public boolean registerUser(User user) {
        // Business Logic: Prevent Duplicate Registration (User Story 1.3)
        if (userDAO.isUsernameTaken(user.getUsername())) {
            System.out.println("Error: Username '" + user.getUsername() + "' is already taken.");
            return false;
        }

        // If username is unique, proceed to save in database
        return userDAO.registerUser(user);
    }

    @Override
    public User loginUser(String username, String password) {
        // Business Logic: Check credentials against database (User Story 1.2)
        User user = userDAO.loginUser(username, password);

        if (user != null) {
            System.out.println("Login Successful! Welcome, " + user.getFirstName());
        } else {
            System.out.println("Invalid username or password. Please try again.");
        }
        return user;
    }

    @Override
    public User loginAdmin(String username, String password) {
        // Delegate the DB check to the DAO
        User admin = userDAO.loginAdmin(username, password);

        if (admin != null) {
            System.out.println("Admin Access Granted! Welcome, " + admin.getFirstName());
        } else {
            System.out.println("Access Denied: Invalid admin credentials.");
        }
        return admin;
    }

}
