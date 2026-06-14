package model;

public class Doctor extends User {

    private String specialization;

    public Doctor(String userId, String name, String email, String specialization) {
        super(userId, name, email, "Doctor");
        this.specialization = specialization;
    }

    @Override
    public void login() {
        System.out.println("Doctor " + name + " logged in.");
    }

    public String getSpecialization() {
        return specialization;
    }
}