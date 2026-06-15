package service;

import model.User;
import patterns.AdminCreator;
import patterns.DoctorCreator;
import patterns.PatientCreator;
import patterns.UserCreator;

public class UserFactoryService {

    public User createUserByRole(String role, String userId, String name, String email) {
        UserCreator creator;

        if (role.equalsIgnoreCase("Patient")) {
            creator = new PatientCreator();
        } 
        else if (role.equalsIgnoreCase("Doctor")) {
            creator = new DoctorCreator();
        } 
        else if (role.equalsIgnoreCase("Admin")) {
            creator = new AdminCreator();
        } 
        else {
            throw new IllegalArgumentException("Invalid role: " + role);
        }

        return creator.createUser(userId, name, email);
    }
}