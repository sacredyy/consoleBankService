package org.bankservice.service;

import org.bankservice.dao.UserDAO;
import org.bankservice.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserService {
    private final UserDAO userDAO = new UserDAO();

    public User create(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user is null");
        }
        return userDAO.saveUser(user);
    }

    public Optional<User> findById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("id is null");
        }
        return userDAO.getUserById(id);
    }

    public List<User> findAll() {
        return userDAO.getAllUsers();
    }
}
