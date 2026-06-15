package patterns;

import model.Patient;
import model.User;

public class PatientCreator implements UserCreator {

    @Override
    public User createUser(String userId, String name, String email) {
        return new Patient(userId, name, email);
    }
}