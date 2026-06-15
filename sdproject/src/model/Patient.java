package model;

public class Patient extends User {

    public Patient(String userId, String name, String email) {
        super(userId, name, email, "Patient");
    }

    @Override
    public void login() {
        System.out.println("Patient " + name + " logged in.");
    }
}