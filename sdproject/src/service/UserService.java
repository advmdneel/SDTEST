package service;

import model.User;
import repository.UserRepository;

import java.util.List;

public class UserService {

    private final UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    public List<User> getAllUsers() {
        return userRepository.getAllUsers();
    }

    public User getUserById(String userId) {
        return userRepository.findById(userId);
    }

    public boolean emailExists(String email) {
        return userRepository.findByEmail(email) != null;
    }

    public User validateLogin(String email, String password) {
        boolean valid = userRepository.validatePassword(email, password);
        if (!valid) return null;
        return userRepository.findByEmail(email);
    }

    public User login(String email, String password) {
        return validateLogin(email, password);
    }
}