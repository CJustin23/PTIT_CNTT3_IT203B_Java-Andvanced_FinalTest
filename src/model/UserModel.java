package model;

public class UserModel {
    private final int id;
    private final String username;
    private final String fullName;
    private final String role;
    private final String status;

    public UserModel(int id, String username, String fullName, String role, String status) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }
}
