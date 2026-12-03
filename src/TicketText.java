import java.text.SimpleDateFormat;

// Decorator pattern: starts with basic ticket info and wraps extra lines around it.
// Ticket  = Border( TimeIn( Basic ) )
// Receipt = Border( Fee( TimeOut( TimeIn( Basic ) ) ) )
public interface TicketText {
    String render();
}

// Prints the basic info: ticket number, plate, vehicle type, and slot.
class BasicTicket implements TicketText {
    private final ParkingRecord record;

    BasicTicket(ParkingRecord record) {
        this.record = record;
    }

    @Override
    public String render() {
        return "Ticket No : " + record.getTicketNo() + "\n"
                + "Plate     : " + record.getVehicle().getPlate() + "\n"
                + "Type      : " + record.getVehicle().getType() + "\n"
                + "Slot      : " + record.getSlot() + "\n";
    }
}

// Base class for ticket wrappers; stores the inner ticket and parking record.
abstract class TicketDecorator implements TicketText {
    protected final TicketText inner;
    protected final ParkingRecord record;
    protected final SimpleDateFormat time = new SimpleDateFormat("hh:mm a");

    TicketDecorator(TicketText inner, ParkingRecord record) {
        this.inner = inner;
        this.record = record;
    }
}

// Adds the entry time line.
class TimeInDecorator extends TicketDecorator {
    TimeInDecorator(TicketText inner, ParkingRecord record) {
        super(inner, record);
    }

    @Override
    public String render() {
        return inner.render() + "Time In   : " + time.format(record.getTimeIn()) + "\n";
    }
}

// Adds the exit time and how many minutes the vehicle stayed.
class TimeOutDecorator extends TicketDecorator {
    TimeOutDecorator(TicketText inner, ParkingRecord record) {
        super(inner, record);
    }

    @Override
    public String render() {
        return inner.render()
                + "Time Out  : " + time.format(record.getTimeOut()) + "\n"
                + "Duration  : " + record.getMinutes() + " min\n";
    }
}

// Adds the billed hours and total fee lines.
class FeeDecorator extends TicketDecorator {
    FeeDecorator(TicketText inner, ParkingRecord record) {
        super(inner, record);
    }

    @Override
    public String render() {
        return inner.render()
                + "------------------------------\n"
                + "Billed    : " + record.getHours() + " hr x PHP " + record.getVehicle().getHourlyRate() + "\n"
                + "TOTAL     : PHP " + record.getFee() + "\n";
    }
}

// Wraps the ticket with the lot header, divider lines, and footer message.
class BorderDecorator extends TicketDecorator {
    private final String title;
    private final String footer;
    private final int width;

    BorderDecorator(TicketText inner, String title, String footer, int width) {
        super(inner, null);
        this.title = title;
        this.footer = footer;
        this.width = Math.max(20, width);
    }

    @Override
    public String render() {
        String line = "=".repeat(width) + "\n";
        String sep = "-".repeat(width) + "\n";
        return line + center("CRA2 PARKING LOT") + center(title) + line
                + inner.render()
                + sep
                + wrapFooter(footer) + "\n"
                + line;
    }

    // Centers a heading line inside the ticket width.
    private String center(String text) {
        int pad = Math.max(0, (width - text.length()) / 2);
        return " ".repeat(pad) + text + "\n";
    }

    // Splits a long footer into multiple lines so it stays inside the border.
    private String wrapFooter(String text) {
        if (text.length() <= width) return text;
        String[] words = text.split(" ");
        StringBuilder sb = new StringBuilder();
        int lineLen = 0;
        for (String w : words) {
            if (lineLen + w.length() + 1 > width) {
                sb.append("\n");
                lineLen = 0;
            } else if (lineLen > 0) {
                sb.append(" ");
                lineLen++;
            }
            sb.append(w);
            lineLen += w.length();
        }
        return sb.toString();
    }
}

// Helper that puts the right decorators together for an entry ticket or an exit receipt.
class Tickets {
    static TicketText ticketFor(ParkingRecord record, int width) {
        TicketText ticket = new BasicTicket(record);
        ticket = new TimeInDecorator(ticket, record);
        return new BorderDecorator(ticket, "PARKING TICKET",
                " Keep this ticket. Present it\n when leaving the parking lot.", width);
    }

    static TicketText receiptFor(ParkingRecord record, int width) {
        TicketText receipt = new BasicTicket(record);
        receipt = new TimeInDecorator(receipt, record);
        receipt = new TimeOutDecorator(receipt, record);
        receipt = new FeeDecorator(receipt, record);
        return new BorderDecorator(receipt, "PARKING RECEIPT", "   Thank you! Drive safely.", width);
    }
}
