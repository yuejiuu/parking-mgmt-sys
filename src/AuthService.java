// Handles logging in and remembers who is currently signed in.
// Any letters-and-numbers username works for testing, except "admin" which needs "admin123".
public class AuthService {
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String USERNAME_PATTERN = "[A-Za-z0-9]+";

    private UserSession currentSession;

    // Checks that the username is not blank and only uses letters and numbers.
    public static boolean isValidUsername(String rawUsername) {
        if (rawUsername == null) {
            return false;
        }
        String trimmed = rawUsername.trim();
        return !trimmed.isEmpty() && trimmed.matches(USERNAME_PATTERN);
    }

    // Checks the username and password, then starts a session if everything is valid.
    public UserSession login(String rawUsername, String rawPassword) throws ParkingException {
        String username = rawUsername == null ? "" : rawUsername.trim();
        String password = rawPassword == null ? "" : rawPassword;

        // Make sure both boxes were filled in
        if (username.isEmpty() || password.trim().isEmpty()) {
            throw new ParkingException("Missing credentials",
                    "Please enter both a username and password.", false);
        }

        // Block special characters and spaces in the username
        if (!isValidUsername(username)) {
            throw new ParkingException("Invalid username",
                    "Username may only contain letters and numbers.", false);
        }

        // Check the password if someone is trying to log in as admin
        if (ADMIN_USERNAME.equals(username)) {
            if (!ADMIN_PASSWORD.equals(password)) {
                throw new ParkingException("Invalid admin password",
                        "Incorrect password for the admin account.", false);
            }
            currentSession = new UserSession(ADMIN_USERNAME, true);
            return currentSession;
        }

        // Otherwise log them in as a normal user
        currentSession = new UserSession(username, false);
        return currentSession;
    }

    // Clears the current login session.
    public void logout() {
        currentSession = null;
    }

    // Returns true only when an admin is currently logged in.
    public boolean isAdmin() {
        return currentSession != null && currentSession.isAdmin();
    }
}
