package model;

public class Admin extends User {

    public Admin(String userId, String name, String email) {
        super(userId, name, email, "Admin");
    }

    @Override
    public void login() {
        System.out.println("Admin " + name + " logged in.");
    }
}