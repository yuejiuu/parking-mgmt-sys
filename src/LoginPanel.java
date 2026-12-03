import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.Arrays;
import java.util.function.Consumer;

// The login page shown first before opening the main parking lot screen.
public final class LoginPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Theme colors shared with the main window
    private static final Color NAVY = new Color(22, 43, 72);
    private static final Color HEADER_SUBTEXT = new Color(184, 206, 232);
    private static final Color BLUE = new Color(0, 122, 204);
    private static final Color RED = new Color(204, 62, 62);
    private static final Color PAGE = new Color(243, 245, 248);
    private static final Color CARD_BORDER = new Color(215, 219, 225);
    private static final Color INPUT_BORDER = new Color(196, 203, 214);
    private static final Color MUTED_TEXT = new Color(102, 114, 130);

    private final transient AuthService authService;
    private final transient Consumer<UserSession> onLoginSuccess;

    private final JTextField usernameTF;
    private final JPasswordField passwordPF;
    private final JCheckBox showPasswordCb;
    private final JLabel errorLbl;
    private final char defaultEchoChar;

    public LoginPanel(AuthService authService, Consumer<UserSession> onLoginSuccess) {
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;

        setLayout(new BorderLayout(0, 10));
        setBackground(PAGE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top navy banner with the app title
        JPanel bannerPnl = new JPanel();
        bannerPnl.setLayout(new BoxLayout(bannerPnl, BoxLayout.Y_AXIS));
        bannerPnl.setBackground(NAVY);
        bannerPnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, BLUE),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel titleLbl = new JLabel("CRA2 PARKING LOT");
        titleLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLbl = new JLabel("Parking Management System");
        subtitleLbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        subtitleLbl.setForeground(HEADER_SUBTEXT);
        subtitleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        bannerPnl.add(titleLbl);
        bannerPnl.add(Box.createVerticalStrut(3));
        bannerPnl.add(subtitleLbl);
        add(bannerPnl, BorderLayout.NORTH);

        // White login card centered in the middle of the window
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(PAGE);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(26, 28, 26, 28)));

        JLabel cardTitleLbl = new JLabel("Sign In");
        cardTitleLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        cardTitleLbl.setForeground(NAVY);
        cardTitleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        Border fieldBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER),
                BorderFactory.createEmptyBorder(6, 10, 6, 10));
        Font fieldLabelFont = new Font(Font.SANS_SERIF, Font.BOLD, 12);
        Font fieldFont = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        Dimension fieldSize = new Dimension(294, 36);

        // Username input
        JLabel userLbl = new JLabel("Username");
        userLbl.setFont(fieldLabelFont);
        userLbl.setForeground(NAVY);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameTF = new JTextField();
        usernameTF.setFont(fieldFont);
        usernameTF.setBorder(fieldBorder);
        usernameTF.setPreferredSize(fieldSize);
        usernameTF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        usernameTF.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password input and show-password checkbox
        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(fieldLabelFont);
        passLbl.setForeground(NAVY);
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordPF = new JPasswordField();
        passwordPF.setFont(fieldFont);
        passwordPF.setBorder(fieldBorder);
        passwordPF.setPreferredSize(fieldSize);
        passwordPF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        passwordPF.setAlignmentX(Component.LEFT_ALIGNMENT);
        defaultEchoChar = passwordPF.getEchoChar();

        showPasswordCb = new JCheckBox("Show password");
        showPasswordCb.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        showPasswordCb.setForeground(MUTED_TEXT);
        showPasswordCb.setBackground(Color.WHITE);
        showPasswordCb.setFocusPainted(false);
        showPasswordCb.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Red error text (uses a space when empty so the card height stays steady)
        errorLbl = new JLabel(" ");
        errorLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        errorLbl.setForeground(RED);
        errorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Submit button
        JButton loginBtn = new JButton("Login");
        loginBtn.setOpaque(true);
        loginBtn.setFocusPainted(false);
        loginBtn.setBackground(BLUE);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        loginBtn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.setPreferredSize(new Dimension(294, 42));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Stack all pieces inside the card
        card.add(cardTitleLbl);
        card.add(Box.createVerticalStrut(18));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(usernameTF);
        card.add(Box.createVerticalStrut(14));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(passwordPF);
        card.add(Box.createVerticalStrut(8));
        card.add(showPasswordCb);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(loginBtn);

        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);

        wireListeners(loginBtn);
    }

    // Hook up the show-password box, typing listeners, Enter key, and Login button
    private void wireListeners(JButton loginBtn) {
        // Show plain text when checked, or hide with dots when unchecked
        showPasswordCb.addActionListener(e ->
                passwordPF.setEchoChar(showPasswordCb.isSelected() ? (char) 0 : defaultEchoChar));

        // Clear any old error message as soon as the user starts typing again
        DocumentListener clearErrorOnEdit = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { clearError(); }
            @Override
            public void removeUpdate(DocumentEvent e) { clearError(); }
            @Override
            public void changedUpdate(DocumentEvent e) { clearError(); }
        };
        usernameTF.getDocument().addDocumentListener(clearErrorOnEdit);
        passwordPF.getDocument().addDocumentListener(clearErrorOnEdit);

        // Pressing Enter in username moves to password, or logs in if password is already filled
        usernameTF.addActionListener(e -> {
            char[] pwd = passwordPF.getPassword();
            boolean hasPassword = pwd.length > 0;
            Arrays.fill(pwd, '\0');
            if (hasPassword) {
                attemptLogin();
            } else {
                passwordPF.requestFocusInWindow();
            }
        });

        passwordPF.addActionListener(e -> attemptLogin());
        loginBtn.addActionListener(e -> attemptLogin());
    }

    // Checks the login info and switches to the app, or shows an error message if it fails
    private void attemptLogin() {
        String username = usernameTF.getText();
        char[] passwordChars = passwordPF.getPassword();
        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        try {
            UserSession session = authService.login(username, password);
            clearFields();
            onLoginSuccess.accept(session);
        } catch (ParkingException ex) {
            errorLbl.setText(ex.getMessage());
            // Put the cursor back in whichever box caused the problem
            if (username.trim().isEmpty() || !AuthService.isValidUsername(username)) {
                usernameTF.requestFocusInWindow();
                usernameTF.selectAll();
            } else {
                passwordPF.requestFocusInWindow();
                passwordPF.selectAll();
            }
        }
    }

    private void clearError() {
        if (!" ".equals(errorLbl.getText())) {
            errorLbl.setText(" ");
        }
    }

    // Wipes the text boxes and resets the show-password checkbox
    private void clearFields() {
        usernameTF.setText("");
        passwordPF.setText("");
        showPasswordCb.setSelected(false);
        passwordPF.setEchoChar(defaultEchoChar);
        clearError();
    }

    // Resets the login form and puts the cursor in the username field
    public void resetAndFocus() {
        clearFields();
        usernameTF.requestFocusInWindow();
    }
}
