package lk.ijse.vidanage_transport.model.tables;

public class UserTbl {
    private int id;
    private String fullName;
    private String username;
    private String email;
    private String role;
    private String status;

    public UserTbl(int id, String fullName, String username, String email, String role, String status) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
}
