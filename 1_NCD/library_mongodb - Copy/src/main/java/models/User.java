package models;

public class User {
    private String username;
    private String password;
    private String role;

    public User(String u, String p, String r) {
        this.username = u;
        this.password = p;
        this.role = r;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
}
