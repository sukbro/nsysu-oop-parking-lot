import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Model of the MVC structure: wraps the backend ParkingLot and notifies every view when it changes (Observer).
// Views never touch ParkingLot directly for writes; they all go through this class.
public class ParkingLotModel
{
    public interface Listener
    {
        void lotChanged();
    }

    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("MM/dd HH:mm");

    private ParkingLot lot;
    private final List<Listener> listeners = new ArrayList<>();
    private final List<LogEntry> activityLog = new ArrayList<>();

    // A log entry keeps the event (text + values), not a finished string, so it can be re-rendered in any language.
    private record LogEntry(LocalDateTime time, Text text, Object[] args)
    {
        String render()
        {
            return time.format(TIME) + "  " + text.get(args);
        }
    }

    public ParkingLotModel(ParkingLot lot)
    {
        this.lot = lot;
    }

    public void addListener(Listener listener)
    {
        listeners.add(listener);
    }

    private void fireChanged()
    {
        for (Listener listener : listeners)
        {
            listener.lotChanged();
        }
    }

    private void log(Text text, Object... args)
    {
        activityLog.add(0, new LogEntry(LocalDateTime.now(), text, args));
    }

    // hoursAgo > 0 simulates an earlier entry time for the demo, exactly like Main.java's setEntryTime(now.minusHours(..)).
    public ParkingTicket park(VehicleKind kind, String plate, int hoursAgo) throws ParkingFullException, DuplicateVehicleException
    {
        Vehicle vehicle = kind.create(plate);
        if (hoursAgo > 0)
        {
            vehicle.setEntryTime(LocalDateTime.now().minusHours(hoursAgo));
        }
        ParkingTicket ticket = lot.parkVehicle(vehicle);
        log(Text.LOG_ENTRY, vehicle.getLicensePlate(), kind.text(), ticket.getSpot().getSpotId(), ticket.getTicketId());
        fireChanged();
        return ticket;
    }

    public double checkout(String ticketId, PaymentProcessor processor) throws InvalidTicketException
    {
        ParkingTicket ticket = findActiveTicket(ticketId);
        double amount = lot.processExit(ticketId, processor);
        String plate = ticket != null ? ticket.getVehicle().getLicensePlate() : ticketId;
        log(Text.LOG_EXIT, plate, (int) amount, processor.getMethodName());
        fireChanged();
        return amount;
    }

    public ParkingTicket findActiveTicket(String ticketId)
    {
        if (ticketId == null)
        {
            return null;
        }
        for (ParkingTicket ticket : lot.getActiveTickets())
        {
            if (ticket.getTicketId().equalsIgnoreCase(ticketId.trim()))
            {
                return ticket;
            }
        }
        return null;
    }

    public ParkingTicket findTicketBySpot(ParkingSpot spot)
    {
        for (ParkingTicket ticket : lot.getActiveTickets())
        {
            if (ticket.getSpot().getSpotId().equals(spot.getSpotId()))
            {
                return ticket;
            }
        }
        return null;
    }

    public void save(File file) throws IOException
    {
        ParkingLotStorage.save(lot, file.getPath());
        log(Text.LOG_SAVED, file.getName());
        fireChanged();
    }

    public void load(File file) throws IOException, ClassNotFoundException
    {
        lot = ParkingLotStorage.load(file.getPath());
        log(Text.LOG_LOADED, file.getName(), lot.getActiveTickets().size());
        fireChanged();
    }

    // Recreates the opening scenario of Main.java so the presentation starts with a populated lot.
    public void seedDemo()
    {
        Object[][] demo = {
            {VehicleKind.MOTORCYCLE, "ABC-123", 2},
            {VehicleKind.CAR, "XYZ-888", 3},
            {VehicleKind.CAR, "DEF-456", 0},
        };
        for (Object[] row : demo)
        {
            try
            {
                park((VehicleKind) row[0], (String) row[1], (Integer) row[2]);
            }
            catch (ParkingFullException | DuplicateVehicleException ignored)
            {
                // Already parked or no room: skip this demo vehicle.
            }
        }
    }

    public ParkingLot getLot()
    {
        return lot;
    }

    public List<String> getActivityLog()
    {
        List<String> lines = new ArrayList<>();
        for (LogEntry entry : activityLog)
        {
            lines.add(entry.render());
        }
        return lines;
    }

    public int countAvailable(SpotType type)
    {
        int total = 0;
        for (ParkingFloor floor : lot.getFloors())
        {
            total += floor.getAvailableCount(type);
        }
        return total;
    }

    public int countSpots(SpotType type)
    {
        int total = 0;
        for (ParkingFloor floor : lot.getFloors())
        {
            for (ParkingSpot spot : floor.getSpots())
            {
                if (spot.getSpotType() == type)
                {
                    total++;
                }
            }
        }
        return total;
    }
}
