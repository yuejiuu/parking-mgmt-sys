// Holds the logged-in user's name and whether they are an admin.
public class UserSession {
    private final String username;
    private final boolean admin;

    public UserSession(String username, boolean admin) {
        this.username = username;
        this.admin = admin;
    }

    public String getUsername() {
        return username;
    }

    public boolean isAdmin() {
        return admin;
    }

    // Label shown next to the username in the top bar
    public String getRoleLabel() {
        return admin ? "Admin" : "User";
    }
}
