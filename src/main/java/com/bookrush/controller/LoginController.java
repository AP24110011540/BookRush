
package com.bookrush.controller;

import com.bookrush.dao.UserDAO;
import com.bookrush.model.User;

public class LoginController {

    private final UserDAO userDAO = new UserDAO();

    public User login(String email, String password) {
        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        return userDAO.loginUser(email.trim(), password);
    }

    public boolean register(String name, String email,
                            String password, String phone,
                            String address) {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            return false;
        }

        User user = new User(
                0,
                name.trim(),
                email.trim(),
                password,
                phone,
                address,
                "CUSTOMER"
        );

        return userDAO.registerUser(user);
    }
}
