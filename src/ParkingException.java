// Custom error thrown when an action is not allowed (like a bad plate, full lot, or bad login).
// The UI catches this and displays the message to the user.
public class ParkingException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String title;
    private final boolean serious; // true shows an error icon, false shows a warning icon

    public ParkingException(String title, String message, boolean serious) {
        super(message);
        this.title = title;
        this.serious = serious;
    }

    public String getTitle() {
        return title;
    }

    public boolean isSerious() {
        return serious;
    }
}
