package patterns;

import model.User;

public interface UserCreator {
    User createUser(String userId, String name, String email);
}