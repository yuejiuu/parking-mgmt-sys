// Keeps track of which plate is parked in each slot (used by ParkingFacade).
public class SlotManager {
    private static final int COLUMNS = 4;
    private final String[] plates; // null means the slot is empty

    public SlotManager(int size) {
        plates = new String[size];
    }

    public int size() {
        return plates.length;
    }

    // Names slots row by row: A1 B1 C1 D1, A2 B2 C2 D2, ...
    public String nameOf(int index) {
        return "" + (char) ('A' + index % COLUMNS) + (index / COLUMNS + 1);
    }

    public String getPlate(int index) {
        return plates[index];
    }

    // Finds the first empty slot and saves the plate there (returns -1 if full).
    public int assignFirstFree(String plate) {
        for (int i = 0; i < plates.length; i++) {
            if (plates[i] == null) {
                plates[i] = plate;
                return i;
            }
        }
        return -1;
    }

    // Clears the slot that currently holds this plate.
    public void release(String plate) {
        for (int i = 0; i < plates.length; i++) {
            if (plate.equals(plates[i])) {
                plates[i] = null;
                return;
            }
        }
    }
}
