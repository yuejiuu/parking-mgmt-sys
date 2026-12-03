import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

// Main window for the parking lot app.
// GUI design patterns used here:
// - Abstract Factory (UIComponentFactory): creates buttons, labels, panels, and borders
// - Builder (SlotButtonBuilder): sets up each slot button one option at a time
// - Composite (SlotComponent, SlotGrid): manages individual slots and the 16-slot grid
// - Observer (LotObserver): refreshes the UI whenever a vehicle parks or checks out
// - Strategy (LayoutStrategy): sets panel layouts (Border, Grid, Flow)
public class ParkingManagementSystem {

    // UI components (keeps the field names used by ParkingManagementSystem.form)
    private JPanel rootPnl;
    private CardLayout rootCardLayout;
    private LoginPanel loginPanel;
    private JPanel mainPnl;
    private JPanel headerPnl;
    private JLabel titleLbl;
    private JLabel dateLbl;
    private JLabel clockLbl;
    private JPanel navPnl;
    private JButton entryBtn;
    private JButton slotBtn;
    private JButton exitBtn;
    private JLabel userRoleLbl;
    private JButton logoutBtn;
    private JPanel entryPnl;
    private JPanel entryLeft;
    private JLabel entryTitleLbl;
    private JTextField platenumTF;
    private JCheckBox twoWheelerCb;
    private JCheckBox fourWheelerCb;
    private ButtonGroup vehicleTypeGroup;
    private JButton parkBtn;
    private JTextField slotNum;
    private JScrollPane ticketScroll;
    private JTextArea ticketArea;
    private JPanel slotPnl;
    private JPanel centerPnl;
    private CardLayout cardLayout;
    private JPanel timeControlPnl;
    private JLabel timeOffsetLbl;

    // Color palette for the window
    private static final Color NAVY = new Color(22, 43, 72);
    private static final Color HEADER_CARD = new Color(30, 56, 92);
    private static final Color HEADER_CARD_BORDER = new Color(56, 92, 138);
    private static final Color HEADER_SUBTEXT = new Color(184, 206, 232);
    private static final Color BLUE = new Color(0, 122, 204);
    private static final Color RED = new Color(204, 62, 62);
    private static final Color GREEN = new Color(46, 160, 67);
    private static final Color PAGE = new Color(243, 245, 248);
    private static final Color GRAY = new Color(224, 228, 234);
    private static final Color PAPER = new Color(255, 253, 240);
    private static final Color ADMIN_BADGE_BG = new Color(230, 242, 255);
    private static final Color ADMIN_BADGE_BORDER = new Color(148, 194, 240);
    private static final Color USER_BADGE_BG = new Color(238, 241, 246);
    private static final Color USER_BADGE_BORDER = new Color(208, 214, 224);

    // Core helpers and UI pattern objects
    private final ParkingFacade lot = new ParkingFacade();
    private final AuthService authService = new AuthService();
    private final VehicleCreator carCreator = new CarCreator();
    private final VehicleCreator motorcycleCreator = new MotorcycleCreator();
    private final UIComponentFactory uiFactory = new DefaultUIComponentFactory();
    private final List<LotObserver> lotObservers = new ArrayList<>();
    private SlotGrid slotGrid;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d, yyyy");
    private final SimpleDateFormat clockFormat = new SimpleDateFormat("hh:mm:ss a");
    private final SimpleDateFormat slotTimeFormat = new SimpleDateFormat("hh:mm a");

    // Sets up the whole window and starts on the login page
    private ParkingManagementSystem() {
        initComponents();
        setupSlotGrid();        // builds the 16 slot buttons (Composite + Builder)
        applyColors();
        addListeners();
        setupTimeControlShortcut();
        startClock();
        registerLotObservers(); // registers UI refresh callbacks (Observer)

        ticketArea.setText("\n  No ticket yet.\n\n  Enter a plate number and\n  press Park Vehicle.");
        showPage(true);
        showLoginScreen();
    }

    // Builds all panels, buttons, and inputs for the main screen and login wrapper
    private void initComponents() {
        // Abstract Factory pattern: create Swing widgets through uiFactory
        mainPnl = uiFactory.createPanel();
        mainPnl.setLayout(new BorderLayout(0, 10));
        mainPnl.setBorder(uiFactory.createEmptyBorder(10, 10, 10, 10));
        mainPnl.setFocusable(true);

        // Top header bar with title on the left and live date/clock badge on the right
        headerPnl = uiFactory.createPanel();
        headerPnl.setLayout(new BorderLayout(16, 0));

        titleLbl = uiFactory.createLabel("CRA2 PARKING LOT");
        titleLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        titleLbl.setForeground(Color.WHITE);
        headerPnl.add(titleLbl, BorderLayout.WEST);

        // Rounded box behind the live date and clock
        JPanel dateClockPnl = new JPanel(new BorderLayout(0, 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(HEADER_CARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(HEADER_CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        dateClockPnl.setOpaque(false);
        dateClockPnl.setBorder(uiFactory.createEmptyBorder(6, 14, 7, 14));

        clockLbl = uiFactory.createLabel("");
        clockLbl.setForeground(Color.WHITE);
        clockLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        clockLbl.setHorizontalAlignment(SwingConstants.CENTER);

        dateLbl = uiFactory.createLabel("");
        dateLbl.setForeground(HEADER_SUBTEXT);
        dateLbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        dateLbl.setHorizontalAlignment(SwingConstants.CENTER);

        dateClockPnl.add(clockLbl, BorderLayout.NORTH);
        dateClockPnl.add(dateLbl, BorderLayout.SOUTH);
        headerPnl.add(dateClockPnl, BorderLayout.EAST);

        // Navigation bar: page/exit buttons on the left, user badge and logout on the right
        navPnl = uiFactory.createPanel();
        navPnl.setLayout(new BorderLayout(8, 0));

        // Strategy pattern: arrange left and right nav groups with FlowLayoutStrategy
        JPanel navLeftPnl = uiFactory.createPanel();
        new FlowLayoutStrategy(FlowLayout.LEFT, 8, 6).layoutContainer(navLeftPnl);
        navLeftPnl.setOpaque(false);

        entryBtn = uiFactory.createButton("Entry");
        slotBtn = uiFactory.createButton("Slot Map");
        exitBtn = uiFactory.createButton("Exit");

        navLeftPnl.add(entryBtn);
        navLeftPnl.add(slotBtn);
        navLeftPnl.add(exitBtn);

        JPanel navRightPnl = uiFactory.createPanel();
        new FlowLayoutStrategy(FlowLayout.RIGHT, 8, 6).layoutContainer(navRightPnl);
        navRightPnl.setOpaque(false);

        userRoleLbl = uiFactory.createLabel("");
        userRoleLbl.setOpaque(true);
        userRoleLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));

        logoutBtn = uiFactory.createButton("Logout");

        navRightPnl.add(userRoleLbl);
        navRightPnl.add(logoutBtn);

        navPnl.add(navLeftPnl, BorderLayout.WEST);
        navPnl.add(navRightPnl, BorderLayout.EAST);

        // Entry page: vehicle form on the left, ticket preview on the right
        entryPnl = uiFactory.createPanel();
        entryPnl.setLayout(new BorderLayout(8, 0));

        entryLeft = uiFactory.createPanel();
        entryLeft.setLayout(new BoxLayout(entryLeft, BoxLayout.Y_AXIS));
        entryLeft.setBorder(BorderFactory.createCompoundBorder(
                uiFactory.createLineBorder(new Color(215, 219, 225)),
                uiFactory.createEmptyBorder(8, 10, 8, 10)));

        entryTitleLbl = uiFactory.createLabel("Vehicle Entry");
        entryTitleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        entryLeft.add(entryTitleLbl);
        entryLeft.add(Box.createVerticalStrut(10));

        platenumTF = uiFactory.createTextField();
        platenumTF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        platenumTF.setAlignmentX(Component.LEFT_ALIGNMENT);
        entryLeft.add(platenumTF);
        entryLeft.add(Box.createVerticalStrut(8));

        // ButtonGroup makes sure only one vehicle type can be ticked at a time
        vehicleTypeGroup = new ButtonGroup();

        twoWheelerCb = uiFactory.createCheckBox("2 Wheeler");
        twoWheelerCb.setBackground(Color.WHITE);
        twoWheelerCb.setAlignmentX(Component.LEFT_ALIGNMENT);
        vehicleTypeGroup.add(twoWheelerCb);
        entryLeft.add(twoWheelerCb);
        entryLeft.add(Box.createVerticalStrut(4));

        fourWheelerCb = uiFactory.createCheckBox("4 Wheeler");
        fourWheelerCb.setBackground(Color.WHITE);
        fourWheelerCb.setAlignmentX(Component.LEFT_ALIGNMENT);
        vehicleTypeGroup.add(fourWheelerCb);
        entryLeft.add(fourWheelerCb);
        entryLeft.add(Box.createVerticalStrut(8));

        parkBtn = uiFactory.createButton("Park Vehicle");
        parkBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        parkBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        entryLeft.add(parkBtn);
        entryLeft.add(Box.createVerticalStrut(8));

        // Read-only box that displays the assigned slot after parking
        slotNum = uiFactory.createTextField();
        slotNum.setEditable(false);
        slotNum.setHorizontalAlignment(SwingConstants.CENTER);
        slotNum.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        slotNum.setAlignmentX(Component.LEFT_ALIGNMENT);
        entryLeft.add(slotNum);
        entryLeft.add(Box.createVerticalGlue());

        entryPnl.add(entryLeft, BorderLayout.WEST);

        // Paper-style box where parking tickets and checkout receipts show up
        ticketArea = new JTextArea();
        ticketArea.setEditable(false);
        ticketArea.setLineWrap(true);
        ticketArea.setWrapStyleWord(true);
        ticketArea.setBorder(uiFactory.createEmptyBorder(10, 10, 10, 10));

        ticketScroll = uiFactory.createScrollPane(ticketArea);
        ticketScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        ticketScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ticketScroll.getViewport().setBackground(PAPER);

        entryPnl.add(ticketScroll, BorderLayout.CENTER);

        // 4x4 grid panel for the 16 parking slots
        slotPnl = uiFactory.createPanel();
        new GridLayoutStrategy(4, 4, 6, 6).layoutContainer(slotPnl);
        slotPnl.setBorder(uiFactory.createEmptyBorder(8, 8, 8, 8));

        // Put the header and navigation bar together at the top
        JPanel topPnl = uiFactory.createPanel();
        new BorderLayoutStrategy().layoutContainer(topPnl);
        topPnl.add(headerPnl, BorderLayout.NORTH);
        topPnl.add(navPnl, BorderLayout.SOUTH);

        // CardLayout flips between the Entry page and the Slot Map page
        centerPnl = uiFactory.createPanel();
        cardLayout = new CardLayout();
        centerPnl.setLayout(cardLayout);
        centerPnl.add(entryPnl, "entry");
        centerPnl.add(slotPnl, "slot");

        // Bottom time-control bar (starts hidden; only admins can toggle it with P or Ctrl+P)
        timeControlPnl = uiFactory.createPanel();
        timeControlPnl.setLayout(new BorderLayout(8, 0));

        timeOffsetLbl = uiFactory.createLabel("Time Sim: Live");
        timeOffsetLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        timeOffsetLbl.setForeground(HEADER_SUBTEXT);
        timeControlPnl.add(timeOffsetLbl, BorderLayout.WEST);

        JPanel timeBtnPnl = uiFactory.createPanel();
        timeBtnPnl.setLayout(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        timeBtnPnl.setOpaque(false);
        timeBtnPnl.add(createTimeButton("+1m", BLUE, () -> adjustSimulatedTime(1)));
        timeBtnPnl.add(createTimeButton("+15m", BLUE, () -> adjustSimulatedTime(15)));
        timeBtnPnl.add(createTimeButton("+1h", BLUE, () -> adjustSimulatedTime(60)));
        timeBtnPnl.add(createTimeButton("+3h", BLUE, () -> adjustSimulatedTime(180)));
        timeBtnPnl.add(createTimeButton("+1d", BLUE, () -> adjustSimulatedTime(1440)));
        timeBtnPnl.add(createTimeButton("Reset", RED, this::resetSimulatedTime));
        timeControlPnl.add(timeBtnPnl, BorderLayout.EAST);
        timeControlPnl.setVisible(false);

        mainPnl.add(topPnl, BorderLayout.NORTH);
        mainPnl.add(centerPnl, BorderLayout.CENTER);
        mainPnl.add(timeControlPnl, BorderLayout.SOUTH);

        // Outer CardLayout switches between the Login page and the main parking screen
        rootCardLayout = new CardLayout();
        rootPnl = uiFactory.createPanel();
        rootPnl.setLayout(rootCardLayout);
        loginPanel = new LoginPanel(authService, this::onLoginSuccess);
        rootPnl.add(loginPanel, "login");
        rootPnl.add(mainPnl, "app");
    }

    // Connects button clicks and pressing Enter in the plate field
    private void addListeners() {
        entryBtn.addActionListener(e -> showPage(true));
        slotBtn.addActionListener(e -> showPage(false));
        exitBtn.addActionListener(e -> exitVehicle());
        logoutBtn.addActionListener(e -> logout());
        parkBtn.addActionListener(e -> parkVehicle());
        platenumTF.addActionListener(e -> parkVehicle());
    }

    // Login and logout handling

    // Switches back to the login screen and hides admin time controls
    private void showLoginScreen() {
        timeControlPnl.setVisible(false);
        rootCardLayout.show(rootPnl, "login");
        loginPanel.resetAndFocus();
        rootPnl.revalidate();
        rootPnl.repaint();
    }

    // Called after a successful login: updates the user badge and opens the main screen
    private void onLoginSuccess(UserSession session) {
        updateUserRoleBadge(session);
        timeControlPnl.setVisible(false);
        updateTimeOffsetLabel();
        showPage(true);
        rootCardLayout.show(rootPnl, "app");
        rootPnl.revalidate();
        rootPnl.repaint();
        // Focus mainPnl so an admin can press P right away without typing into the plate box
        SwingUtilities.invokeLater(mainPnl::requestFocusInWindow);
    }

    // Logs out the current user without clearing any parked vehicles
    private void logout() {
        timeControlPnl.setVisible(false);
        authService.logout();
        userRoleLbl.setText("");
        userRoleLbl.setToolTipText(null);
        showLoginScreen();
    }

    // Updates the small user/role pill in the top bar (shortens long usernames with "...")
    private void updateUserRoleBadge(UserSession session) {
        String username = session.getUsername();
        String displayName = username.length() > 12 ? username.substring(0, 11) + "..." : username;
        userRoleLbl.setText(displayName + " (" + session.getRoleLabel() + ")");
        userRoleLbl.setToolTipText("Signed in as " + username + " (" + session.getRoleLabel() + ")");
        if (session.isAdmin()) {
            userRoleLbl.setBackground(ADMIN_BADGE_BG);
            userRoleLbl.setForeground(BLUE);
            userRoleLbl.setBorder(BorderFactory.createCompoundBorder(
                    uiFactory.createLineBorder(ADMIN_BADGE_BORDER),
                    uiFactory.createEmptyBorder(5, 9, 5, 9)));
        } else {
            userRoleLbl.setBackground(USER_BADGE_BG);
            userRoleLbl.setForeground(NAVY);
            userRoleLbl.setBorder(BorderFactory.createCompoundBorder(
                    uiFactory.createLineBorder(USER_BADGE_BORDER),
                    uiFactory.createEmptyBorder(5, 9, 5, 9)));
        }
    }

    // Switches between the Entry page (true) and the Slot Map page (false)
    private void showPage(boolean entryPage) {
        cardLayout.show(centerPnl, entryPage ? "entry" : "slot");
        colorNavButton(entryBtn, entryPage);
        colorNavButton(slotBtn, !entryPage);
    }

    // Validates the form, parks the vehicle, prints its ticket, and refreshes the UI
    private void parkVehicle() {
        try {
            if (!twoWheelerCb.isSelected() && !fourWheelerCb.isSelected()) {
                throw new ParkingException("Missing vehicle type",
                        "Please select a vehicle type (2 Wheeler or 4 Wheeler).", false);
            }
            VehicleCreator creator = twoWheelerCb.isSelected() ? motorcycleCreator : carCreator;
            Vehicle vehicle = creator.createVehicle(platenumTF.getText().trim().toUpperCase());

            ParkingRecord record = lot.park(vehicle);

            int ticketWidth = calculateTicketWidth();
            ticketArea.setText(Tickets.ticketFor(record, ticketWidth).render());
            slotNum.setText("Slot " + record.getSlot());
            platenumTF.setText("");
            vehicleTypeGroup.clearSelection();
            platenumTF.requestFocusInWindow();
            notifyLotObservers();
        } catch (ParkingException ex) {
            showError(ex);
        }
    }

    // Lets the user pick a parked plate from a popup list and confirm checkout
    private void exitVehicle() {
        String[] plates = lot.getParkedPlates();
        if (plates.length == 0) {
            JOptionPane.showMessageDialog(mainPnl, "There are no parked vehicles.",
                    "Exit", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Object choice = JOptionPane.showInputDialog(mainPnl, "Select the vehicle that is leaving:",
                "Exit vehicle", JOptionPane.QUESTION_MESSAGE, null, plates, plates[0]);
        if (choice == null) {
            return;
        }

        int sure = JOptionPane.showConfirmDialog(mainPnl,
                "Check out " + choice + " and compute the parking fee?",
                "Confirm exit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (sure == JOptionPane.YES_OPTION) {
            finishCheckOut((String) choice);
        }
    }

    // Checks out the vehicle, prints the receipt, and updates the slot map
    private void finishCheckOut(String plate) {
        try {
            ParkingRecord record = lot.checkOut(plate);

            int ticketWidth = calculateTicketWidth();
            ticketArea.setText(Tickets.receiptFor(record, ticketWidth).render());
            slotNum.setText("");
            showPage(true);
            notifyLotObservers();
        } catch (ParkingException ex) {
            showError(ex);
        }
    }

    // Shows a popup with details for the clicked slot and offers to check out if occupied
    private void showSlotInfo(int index) {
        String plate = lot.getSlotPlate(index);
        String slotName = lot.getSlotName(index);

        if (plate == null) {
            JOptionPane.showMessageDialog(mainPnl, "Slot " + slotName + " is free.",
                    "Slot " + slotName, JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ParkingRecord record = lot.getRecord(plate);
        String info = "Plate:  " + plate
                + "\nType:   " + record.getVehicle().getType()
                + "\nTime in:  " + slotTimeFormat.format(record.getTimeIn())
                + "\n\nCheck out this vehicle now?";
        Icon picture = new VehicleIcon(record.getVehicle().getType(), NAVY, PAGE, 70);
        int answer = JOptionPane.showConfirmDialog(mainPnl, info, "Slot " + slotName,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, picture);
        if (answer == JOptionPane.YES_OPTION) {
            finishCheckOut(plate);
        }
    }

    // Updates every slot button to green (free) or red with icon + plate (taken)
    private void refreshSlotMap() {
        for (int i = 0; i < slotGrid.size(); i++) {
            SlotComponent slot = slotGrid.get(i);
            String plate = lot.getSlotPlate(i);
            String name = lot.getSlotName(i);

            if (plate == null) {
                slot.setFree(name);
            } else {
                String type = lot.getRecord(plate).getVehicle().getType();
                slot.setOccupied(name, plate, type);
            }
        }
    }

    // Displays a ParkingException as a warning or error popup
    private void showError(ParkingException ex) {
        int type = ex.isSerious() ? JOptionPane.ERROR_MESSAGE : JOptionPane.WARNING_MESSAGE;
        JOptionPane.showMessageDialog(mainPnl, ex.getMessage(), ex.getTitle(), type);
    }

    // Applies background colors, fonts, and borders across the main screen
    private void applyColors() {
        mainPnl.setBackground(PAGE);
        paintPanels(mainPnl);

        // Header bar
        headerPnl.setBackground(NAVY);
        headerPnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, BLUE),
                uiFactory.createEmptyBorder(10, 16, 10, 16)));

        // Navigation bar
        navPnl.setBackground(Color.WHITE);
        colorButton(exitBtn, RED);
        colorButton(logoutBtn, GRAY);
        logoutBtn.setForeground(NAVY);
        logoutBtn.setBorder(uiFactory.createEmptyBorder(9, 14, 9, 14));

        // Entry form
        entryLeft.setBackground(Color.WHITE);
        entryTitleLbl.setFont(entryTitleLbl.getFont().deriveFont(Font.BOLD, 15f));
        entryTitleLbl.setForeground(NAVY);
        platenumTF.setFont(platenumTF.getFont().deriveFont(Font.BOLD, 14f));
        slotNum.setFont(slotNum.getFont().deriveFont(Font.BOLD, 14f));
        slotNum.setBackground(new Color(232, 244, 255));
        colorButton(parkBtn, BLUE);

        // Ticket display
        ticketArea.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        ticketArea.setBackground(PAPER);
        ticketScroll.setBorder(BorderFactory.createTitledBorder(
                uiFactory.createLineBorder(new Color(215, 219, 225)), "Parking Ticket"));

        // Slot map
        slotPnl.setBackground(Color.WHITE);

        // Admin time-control bar
        timeControlPnl.setBackground(NAVY);
        timeControlPnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, BLUE),
                uiFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    // Styles a button with flat color, bold text, and padding
    private void colorButton(JButton button, Color color) {
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13f));
        button.setBorder(uiFactory.createEmptyBorder(9, 18, 9, 18));
    }

    // Highlights the active nav tab in blue and keeps the other one gray
    private void colorNavButton(JButton button, boolean selected) {
        colorButton(button, selected ? BLUE : GRAY);
        button.setForeground(selected ? Color.WHITE : NAVY);
    }

    // Sets the default light page background on all nested panels
    private void paintPanels(Container parent) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JPanel panel) {
                panel.setBackground(PAGE);
                paintPanels(panel);
            }
        }
    }

    // Starts a 1-second timer to keep the header clock ticking
    private void startClock() {
        updateClock();
        Timer timer = new Timer(1000, e -> updateClock());
        timer.start();
    }

    private void updateClock() {
        Date now = lot.getCurrentTime();
        dateLbl.setText(dateFormat.format(now));
        clockLbl.setText(clockFormat.format(now));
    }

    // Helper to build the small +1m, +15m, +1h, +3h, +1d, and Reset buttons
    private JButton createTimeButton(String label, Color bg, Runnable action) {
        JButton btn = uiFactory.createButton(label);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        btn.setBorder(uiFactory.createEmptyBorder(4, 9, 4, 9));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    // Sets up P, Shift+P, and Ctrl+P shortcuts so only admins can toggle time controls
    private void setupTimeControlShortcut() {
        InputMap inputMap = mainPnl.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = mainPnl.getActionMap();

        // Ctrl+P works anywhere on the main screen for admins
        Action toggleAlways = new AbstractAction() {
            @Override
            public boolean isEnabled() {
                return authService.isAdmin() && mainPnl.isShowing();
            }

            @Override
            public void actionPerformed(ActionEvent e) {
                toggleTimeControls();
            }
        };

        // Plain P and Shift+P only trigger when not typing inside a text box
        Action toggleWhenNotTyping = new AbstractAction() {
            @Override
            public boolean isEnabled() {
                if (!authService.isAdmin() || !mainPnl.isShowing()) {
                    return false;
                }
                Component focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                return !(focusOwner instanceof JTextComponent textComponent && textComponent.isEditable());
            }

            @Override
            public void actionPerformed(ActionEvent e) {
                toggleTimeControls();
            }
        };

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "toggleTimeControlsPlain");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.SHIFT_DOWN_MASK), "toggleTimeControlsPlain");
        actionMap.put("toggleTimeControlsPlain", toggleWhenNotTyping);

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK), "toggleTimeControlsCtrl");
        actionMap.put("toggleTimeControlsCtrl", toggleAlways);
    }

    // Shows or hides the bottom time bar (blocked if the user is not an admin)
    private void toggleTimeControls() {
        if (!authService.isAdmin()) {
            timeControlPnl.setVisible(false);
            return;
        }
        timeControlPnl.setVisible(!timeControlPnl.isVisible());
        mainPnl.revalidate();
        mainPnl.repaint();
    }

    // Shifts the test clock forward or backward (admin only)
    private void adjustSimulatedTime(long minutes) {
        if (!authService.isAdmin()) {
            return;
        }
        lot.advanceTimeMinutes(minutes);
        updateClock();
        updateTimeOffsetLabel();
    }

    // Resets the test clock back to real time (admin only)
    private void resetSimulatedTime() {
        if (!authService.isAdmin()) {
            return;
        }
        lot.resetTime();
        updateClock();
        updateTimeOffsetLabel();
    }

    // Updates the "Time Sim" label to show either Live or the current offset (e.g. +1h 15m)
    private void updateTimeOffsetLabel() {
        long offset = lot.getTimeOffsetMinutes();
        if (offset == 0) {
            timeOffsetLbl.setText("Time Sim: Live");
            timeOffsetLbl.setForeground(HEADER_SUBTEXT);
            return;
        }
        String sign = offset > 0 ? "+" : "-";
        long abs = Math.abs(offset);
        long days = abs / 1440;
        long hours = (abs % 1440) / 60;
        long mins = abs % 60;
        StringBuilder sb = new StringBuilder("Time Sim: ").append(sign);
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (mins > 0 || (days == 0 && hours == 0)) sb.append(mins).append("m");
        timeOffsetLbl.setText(sb.toString().trim());
        timeOffsetLbl.setForeground(Color.WHITE);
    }

    // Figures out how many characters fit across the ticket box so borders line up neatly
    private int calculateTicketWidth() {
        FontMetrics fm = ticketArea.getFontMetrics(ticketArea.getFont());
        int charW = fm.charWidth('0');
        if (charW <= 0) return 40;
        int avail = ticketArea.getWidth() - ticketArea.getInsets().left - ticketArea.getInsets().right;
        return Math.max(20, avail / charW);
    }

    // Observer pattern: tells the slot map and ticket box to refresh after lot changes

    private void registerLotObservers() {
        lotObservers.add(this::refreshSlotMap);
        lotObservers.add(this::repaintTicketArea);
    }

    private void notifyLotObservers() {
        for (LotObserver obs : lotObservers) {
            obs.onLotChanged();
        }
    }

    private void repaintTicketArea() {
        ticketArea.revalidate();
        ticketArea.repaint();
    }

    @FunctionalInterface
    public interface LotObserver {
        void onLotChanged();
    }

    // Composite + Builder patterns: builds all 16 slot buttons and puts them in slotGrid
    private void setupSlotGrid() {
        slotPnl.removeAll();
        SlotButtonBuilder builder = new SlotButtonBuilder(uiFactory)
                .setFont(uiFactory.createDefaultFont().deriveFont(Font.BOLD, 13f))
                .setForeground(Color.WHITE)
                .setVerticalTextPosition(SwingConstants.BOTTOM)
                .setHorizontalTextPosition(SwingConstants.CENTER);

        int slotCount = lot.getSlotCount();
        slotGrid = new SlotGrid();

        for (int i = 0; i < slotCount; i++) {
            final int index = i;
            SlotComponent slot = builder
                    .setName(lot.getSlotName(i))
                    .setActionListener(e -> showSlotInfo(index))
                    .build();
            slotGrid.add(slot);
            slotPnl.add(slot.getButton());
        }
        refreshSlotMap();
        slotPnl.revalidate();
        slotPnl.repaint();
    }

    // Abstract Factory pattern: creates the Swing components and borders used in the UI
    public interface UIComponentFactory {
        JButton createButton(String text);
        JLabel createLabel(String text);
        JTextField createTextField();
        JCheckBox createCheckBox(String text);
        JPanel createPanel();
        JScrollPane createScrollPane(JComponent view);
        Font createDefaultFont();
        Border createLineBorder(Color color);
        Border createEmptyBorder(int top, int left, int bottom, int right);
    }

    public static class DefaultUIComponentFactory implements UIComponentFactory {
        @Override
        public JButton createButton(String text) {
            JButton btn = new JButton(text);
            btn.setOpaque(true);
            btn.setFocusPainted(false);
            return btn;
        }

        @Override public JLabel createLabel(String text) { return new JLabel(text); }
        @Override public JTextField createTextField() { return new JTextField(); }
        @Override public JCheckBox createCheckBox(String text) { return new JCheckBox(text); }
        @Override public JPanel createPanel() { return new JPanel(); }
        @Override public JScrollPane createScrollPane(JComponent view) { return new JScrollPane(view); }
        @Override public Font createDefaultFont() { return new Font(Font.SANS_SERIF, Font.PLAIN, 12); }
        @Override public Border createLineBorder(Color color) { return BorderFactory.createLineBorder(color); }
        @Override public Border createEmptyBorder(int top, int left, int bottom, int right) {
            return BorderFactory.createEmptyBorder(top, left, bottom, right);
        }
    }

    // Builder pattern: configures one slot button step by step
    public static class SlotButtonBuilder {
        private final UIComponentFactory factory;
        private String name = "";
        private Font font;
        private Color foreground;
        private int verticalTextPos = SwingConstants.CENTER;
        private int horizontalTextPos = SwingConstants.CENTER;
        private Consumer<ActionEvent> actionListener;

        public SlotButtonBuilder(UIComponentFactory factory) {
            this.factory = factory;
        }

        public SlotButtonBuilder setName(String name) { this.name = name; return this; }
        public SlotButtonBuilder setFont(Font font) { this.font = font; return this; }
        public SlotButtonBuilder setForeground(Color c) { this.foreground = c; return this; }
        public SlotButtonBuilder setVerticalTextPosition(int pos) { this.verticalTextPos = pos; return this; }
        public SlotButtonBuilder setHorizontalTextPosition(int pos) { this.horizontalTextPos = pos; return this; }
        public SlotButtonBuilder setActionListener(Consumer<ActionEvent> listener) {
            this.actionListener = listener;
            return this;
        }

        public SlotComponent build() {
            JButton btn = factory.createButton(name);
            if (font != null) btn.setFont(font);
            if (foreground != null) btn.setForeground(foreground);
            btn.setVerticalTextPosition(verticalTextPos);
            btn.setHorizontalTextPosition(horizontalTextPos);
            if (actionListener != null) btn.addActionListener(actionListener::accept);
            return new SlotComponent(btn);
        }
    }

    // Composite pattern: one slot button (leaf) and the list of all slots (SlotGrid)
    public static class SlotComponent {
        private final JButton button;

        public SlotComponent(JButton button) {
            this.button = button;
        }

        public JButton getButton() {
            return button;
        }

        // Marks this slot button green and empty
        public void setFree(String slotName) {
            button.setBackground(GREEN);
            button.setIcon(null);
            button.setText(slotName);
        }

        // Marks this slot button red with the vehicle picture and plate number
        public void setOccupied(String slotName, String plate, String type) {
            button.setBackground(RED);
            button.setIcon(new VehicleIcon(type, Color.WHITE, RED, 48));
            button.setText("<html><center>" + slotName + "<br><small>" + plate + "</small></center></html>");
        }
    }

    public static class SlotGrid {
        private final List<SlotComponent> slots = new ArrayList<>();

        public void add(SlotComponent slot) { slots.add(slot); }
        public SlotComponent get(int index) { return slots.get(index); }
        public int size() { return slots.size(); }
    }

    // Strategy pattern: lets us apply different layouts (Border, Grid, Flow) to containers
    public interface LayoutStrategy {
        void layoutContainer(Container parent);
    }

    public static class BorderLayoutStrategy implements LayoutStrategy {
        @Override
        public void layoutContainer(Container parent) {
            parent.setLayout(new BorderLayout());
        }
    }

    public static class GridLayoutStrategy implements LayoutStrategy {
        private final int rows;
        private final int cols;
        private final int hgap;
        private final int vgap;

        public GridLayoutStrategy(int rows, int cols, int hgap, int vgap) {
            this.rows = rows;
            this.cols = cols;
            this.hgap = hgap;
            this.vgap = vgap;
        }

        @Override
        public void layoutContainer(Container parent) {
            parent.setLayout(new GridLayout(rows, cols, hgap, vgap));
        }
    }

    public static class FlowLayoutStrategy implements LayoutStrategy {
        private final int align;
        private final int hgap;
        private final int vgap;

        public FlowLayoutStrategy(int align, int hgap, int vgap) {
            this.align = align;
            this.hgap = hgap;
            this.vgap = vgap;
        }

        @Override
        public void layoutContainer(Container parent) {
            parent.setLayout(new FlowLayout(align, hgap, vgap));
        }
    }

    // Starts the app on the Swing UI thread
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Could not load the look and feel: " + e.getMessage(),
                        "Warning", JOptionPane.WARNING_MESSAGE);
            }
            ParkingManagementSystem app = new ParkingManagementSystem();
            JFrame frame = new JFrame("CRA2 Parking Lot");
            frame.setContentPane(app.rootPnl);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 620);
            frame.setMinimumSize(new Dimension(540, 540));
            frame.setResizable(false); // keep a fixed window size
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            app.loginPanel.resetAndFocus();
        });
    }
}
