package patterns;

import model.Admin;
import model.User;

public class AdminCreator implements UserCreator {

    @Override
    public User createUser(String userId, String name, String email) {
        return new Admin(userId, name, email);
    }
}