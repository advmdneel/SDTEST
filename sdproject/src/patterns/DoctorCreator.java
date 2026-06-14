package patterns;

import model.Doctor;
import model.User;

public class DoctorCreator implements UserCreator {

    @Override
    public User createUser(String userId, String name, String email) {
        return new Doctor(userId, name, email, "General Medicine");
    }
}