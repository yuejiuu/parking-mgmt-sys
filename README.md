# CRA2 Parking Management System

**Group 1**

```
Aguanta, Job Marco Angelus G.
Baran, Antonio Ymanuel A.
Pesirla, Adrian Laurence R.
Villaflor, Inigo Dominique
Villarta, John Lhendon P.
```

A parking lot management system built with Java Swing and the IntelliJ GUI Designer. Users sign in on a login screen before entering the workspace. Each vehicle is checked, assigned a slot and given a numbered parking ticket on entry. When it leaves, the fee is computed and a receipt is printed. The whole lot can be viewed on a color-coded slot map.

> **Status:** login with role-based admin controls, parking, ticketing, check-out with fee and receipt, the slot map, navigation and error handling are working. Payment handling, saving data and reports are still planned.

## How to run

### IntelliJ IDEA
1. Open the project in IntelliJ IDEA.
2. Run the `ParkingManagementSystem` class (it holds the `main` method and the window).

### Command line (JDK 16+)
Because `ParkingManagementSystem` builds its Swing layout programmatically, you can also compile and run it directly from the terminal:

```bash
javac -d out src/*.java
java -cp out ParkingManagementSystem
```

## Features

### Login & Roles
- The app opens on a **Login** screen (`Sign In`) before entering the parking lot workspace.
- **Test mode (standard user):** any non-empty alphanumeric username (letters and numbers only—no spaces or special characters) and non-empty password signs in as a standard user.
- **Admin login:** exact username `admin` with password `admin123` signs in as an admin and unlocks the hidden time controls. Entering `admin` with any other password is rejected.
- Includes a **Show password** checkbox, **Enter**-key navigation/submit, and inline red validation messages right on the card.
- After signing in, the navigation bar shows the active user/role badge (e.g. `john (User)` or `admin (Admin)`) and a **Logout** button to switch accounts without clearing parked vehicles.

### Navigation
- **Entry** page: the vehicle entry form and the ticket / receipt area.
- **Slot Map** page: a 4x4 map of all 16 parking slots.
- The selected page's button is highlighted, and you can switch between the two pages at any time.
- **Exit** (red button) checks a vehicle out.
- **Logout** hides any open admin time controls and returns to the Login screen.

### Vehicle entry
- Enter a plate number and tick **2 Wheeler** (Motorcycle) or **4 Wheeler** (Car). Both checkboxes start unticked on launch and automatically clear after each vehicle is parked.
- The vehicle is automatically assigned the first free slot, and the slot (e.g. `B2`) is shown right away.
- Press **Enter** or click **Park Vehicle** to park.

### Plate number checker
Each vehicle type knows its own Philippine plate rule. Spaces and dashes are ignored, letters are made uppercase, and only letters and numbers are allowed.

| Vehicle type | Rule | Example |
|---|---|---|
| Car | 3 letters + 4 digits (7 characters, any order) | `ABC 1234` |
| Motorcycle | 3 letters + 3 digits (6 characters, any order) | `AB123C` |

- If a plate is rejected, the message says how many letters and digits were entered and what is required.

### Parking ticket
- A ticket is printed in the ticket area for every vehicle parked.
- It includes the ticket number (T-0001, T-0002, ...), plate number, vehicle type, slot and time in.

### Exit, fee and receipt
- Click **Exit**, pick the vehicle that is leaving from the list of parked plates (sorted A-Z) and confirm. You can also click a taken slot on the slot map and choose to check that vehicle out.
- The slot is freed and a receipt is printed on the Entry page with the time in, time out, duration, billed hours and the total.
- **Fee** = billed hours x hourly rate. Hours are rounded up with a minimum of 1 hour.
- **Admin-Only Time Controls (for fee demos):** When signed in as **`admin`** (`admin123`), press **`P`** (when not typing in a text box) or **`Ctrl+P`** (anywhere on the main screen) to toggle a bottom time-simulation bar (`+1m`, `+15m`, `+1h`, `+3h`, `+1d`, `Reset`) that shifts the live clock and checkout calculations. Standard users have no access to these controls.

| Vehicle type | Rate per hour |
|---|---|
| Motorcycle | PHP 20 |
| Car | PHP 40 |

### Slot map
- Slots are named across the rows: `A1 B1 C1 D1` / `A2 B2 C2 D2` / ... / `A4 B4 C4 D4`.
- Free slots are **green** and taken slots are **red**. A taken slot shows a small picture of the vehicle type and the plate number parked in it.
- Click any slot to see its details (plate, vehicle type, time in) or to check the vehicle out.

### Error handling
- **Login screen** (inline red validation messages):
  - Empty or whitespace-only username or password
  - Username containing spaces or special characters (only letters and numbers allowed)
  - Incorrect password for the `admin` account
- **Parking workspace** (`JOptionPane` dialogs):
  - No vehicle type selected (neither **2 Wheeler** nor **4 Wheeler** ticked)
  - Empty plate number
  - Invalid plate number for the chosen vehicle type
  - Vehicle already parked (duplicate plate)
  - Parking lot full
  - Vehicle not found when checking out

### Design
- Fixed `600x620` window with a startup login card matching the main navy/blue/light-gray palette.
- Navy header with a live date and clock badge, plus a user/role pill and Logout button in the navigation bar.
- Color-coded buttons, cards, slot map and a paper-style ticket area.
- Vehicle pictures are drawn with Java2D (`VehicleIcon`), so the project needs no image files.

## How it works

```
Login: Sign In -> Username & Password Check -> Main Workspace (Admin unlocks P / Ctrl+P Time Controls)
Entry: Vehicle Enters -> Plate Validation -> Slot Assignment -> Ticket Printed -> Slot Map Updated
Exit:  Vehicle Selected -> Fee Computed -> Slot Freed -> Receipt Printed -> Slot Map Updated
```

## Design patterns

| Pattern | Type | Where | What it does |
|---|---|---|---|
| Factory Method | Creational | `VehicleCreator` and its subclasses | Creates the `Car` or `Motorcycle` object. Adding a new vehicle type needs one new `Vehicle` class and one new creator. |
| Abstract Factory | Creational | `UIComponentFactory` / `DefaultUIComponentFactory` | Creates themed Swing components, fonts, and borders inside `ParkingManagementSystem`. |
| Builder | Creational | `SlotButtonBuilder` | Constructs configured `SlotComponent` buttons step by step for the slot map. |
| Facade | Structural | `ParkingFacade` | The single entry point the GUI uses for all parking operations. It hides the slot manager, fee calculator, validation rules, ticket numbering, and simulated clock offset. |
| Decorator | Structural | `TicketText` and its decorators | Builds the ticket and the receipt by wrapping a `BasicTicket` with time, fee and border decorators. |
| Composite | Structural | `SlotComponent` and `SlotGrid` | Manages individual slot buttons (and their free/occupied display) alongside the 16-slot grid. |
| Observer | Behavioral | `LotObserver` | Refreshes the slot map and ticket area whenever a vehicle parks or checks out. |
| Strategy | Behavioral | `LayoutStrategy` and its subclasses | Applies container layouts (`BorderLayoutStrategy`, `GridLayoutStrategy`, `FlowLayoutStrategy`) to panels. |

The full class diagram is in `src/class_diagram.mermaid`.

## Project structure

| File | Role |
|---|---|
| `ParkingManagementSystem.java` / `ParkingManagementSystem.form` | Main window (GUI only) and the program entry point |
| `LoginPanel.java` | Startup login screen matching the app palette |
| `AuthService.java` | Test-mode login validation (alphanumeric usernames, `admin` / `admin123`) and session tracking |
| `UserSession.java` | Active signed-in user and role (`Admin` / `User`) |
| `ParkingFacade.java` | Facade: park, check out, look up vehicles, and manage simulated time offset |
| `SlotManager.java` | Tracks which plate is in which slot |
| `FeeCalculator.java` | Minutes parked, billed hours and the fee |
| `ParkingRecord.java` | Everything about one parked vehicle (used by the ticket and receipt) |
| `ParkingException.java` | Custom error shown in parking dialogs or inline on the login screen |
| `Vehicle.java` | Vehicle base class, plate checker, `Car` and `Motorcycle` |
| `VehicleCreator.java` | Factory Method creators for `Car` and `Motorcycle` |
| `TicketText.java` | Decorator classes for the ticket and receipt |
| `VehicleIcon.java` | Java2D car and motorcycle icons on the slot map and slot detail dialog |
| `class_diagram.mermaid` | Mermaid UML class diagram of the entire project |

## Planned features
- Payment handling (the receipt shows the total, but no payment is recorded yet)
- Saving data to a file or database (everything is cleared when the program closes)
- Reports
