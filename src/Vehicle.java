// Factory Method product: base class for each vehicle type.
// Each subclass sets its own type name, hourly rate, and plate number rule.
public abstract class Vehicle {
    private final String plate; // saved in uppercase with no spaces or dashes, e.g. ABC1234

    protected Vehicle(String plate) {
        this.plate = plate.replaceAll("[\\s-]", "").toUpperCase();
    }

    // Formats the plate nicely for display: puts a space between letters and digits
    // (like ABC 1234 or 123 ABC), while leaving mixed plates like GA660C as they are.
    public String getPlate() {
        if (plate.matches("[A-Z]+[0-9]+")) {
            int split = 0;
            while (Character.isLetter(plate.charAt(split))) split++;
            return plate.substring(0, split) + " " + plate.substring(split);
        }
        if (plate.matches("[0-9]+[A-Z]+")) {
            int split = 0;
            while (Character.isDigit(plate.charAt(split))) split++;
            return plate.substring(0, split) + " " + plate.substring(split);
        }
        return plate;
    }

    // Checks that the plate only has letters/digits and matches the required counts for this vehicle.
    public boolean hasValidPlate() {
        return hasOnlyLettersAndDigits()
                && countLetters() == getRequiredLetters()
                && countDigits() == getRequiredDigits();
    }

    public boolean hasOnlyLettersAndDigits() {
        return plate.matches("[A-Z0-9]*");
    }

    // Counts how many letters are in the plate.
    public int countLetters() {
        int count = 0;
        for (char c : plate.toCharArray()) {
            if (c >= 'A' && c <= 'Z') count++;
        }
        return count;
    }

    // Counts how many numbers are in the plate.
    public int countDigits() {
        int count = 0;
        for (char c : plate.toCharArray()) {
            if (c >= '0' && c <= '9') count++;
        }
        return count;
    }

    public int countCharacters() {
        return plate.length();
    }

    // Details provided by each vehicle subclass
    public abstract String getType();

    public abstract int getHourlyRate();       // rate in PHP per hour

    public abstract int getRequiredLetters();  // needed number of letters

    public abstract int getRequiredDigits();   // needed number of digits

    public abstract String getPlateHint();     // example text shown on invalid plates
}

class Car extends Vehicle {
    Car(String plate) { super(plate); }
    @Override public String getType() { return "Car"; }
    @Override public int getHourlyRate() { return 40; }
    @Override public int getRequiredLetters() { return 3; }
    @Override public int getRequiredDigits() { return 4; }
    @Override public String getPlateHint() { return "Car plate: 3 letters + 4 digits (7 characters, any order), e.g. ABC 1234"; }
}

class Motorcycle extends Vehicle {
    Motorcycle(String plate) { super(plate); }
    @Override public String getType() { return "Motorcycle"; }
    @Override public int getHourlyRate() { return 20; }
    @Override public int getRequiredLetters() { return 3; }
    @Override public int getRequiredDigits() { return 3; }
    @Override public String getPlateHint() { return "Motorcycle plate: 3 letters + 3 digits (6 characters, any order), e.g. ABC 123 or GA660C"; }
}
