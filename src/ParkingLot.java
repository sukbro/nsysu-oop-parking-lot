import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Facade managing floors (composition), active tickets (association), and entry/exit workflows.
public class ParkingLot implements Serializable 
{
    private final String name;
    private final List<ParkingFloor> floors;
    private final Map<String,ParkingTicket> activeTickets;
    private int lastTicketSeq;

    public ParkingLot(String name,int numFloors) 
    {
        this(name,numFloors,5,10);
    }

    public ParkingLot(String name,int numFloors,int compactCap,int regularCap) 
    {
        if (name == null || name.trim().isEmpty()) 
        {
            throw new IllegalArgumentException("Parking lot name must not be null or blank.");
        }
        if (numFloors <= 0) 
        {
            throw new IllegalArgumentException("Parking lot must have at least one floor.");
        }
        this.name = name.trim();
        this.floors = new ArrayList<>();
        this.activeTickets = new LinkedHashMap<>();
        this.lastTicketSeq = 0;

        // Composition: ParkingFloor instances are instantiated inside ParkingLot.
        for (int i = 1;i <= numFloors;i++) 
        {
            floors.add(new ParkingFloor(i,compactCap,regularCap));
        }
    }

    public ParkingTicket parkVehicle(Vehicle vehicle) throws ParkingFullException, DuplicateVehicleException 
    {
        if (vehicle == null) 
        {
            throw new IllegalArgumentException("Vehicle must not be null.");
        }
        if (isVehicleParked(vehicle.getLicensePlate())) 
        {
            throw new DuplicateVehicleException("Vehicle " + vehicle.getLicensePlate() + " is already parked in " + name + ".");
        }

        ParkingSpot allocatedSpot = null;
        for (ParkingFloor floor : floors) 
        {
            allocatedSpot = floor.findAvailableSpot(vehicle);
            if (allocatedSpot != null) 
            {
                break;
            }
        }
        if (allocatedSpot == null) 
        {
            throw new ParkingFullException("No available spot in " + name + " for " + vehicle.getClass().getSimpleName() + " (" + vehicle.getLicensePlate() + ").");
        }

        if (vehicle.getEntryTime() == null) 
        {
            vehicle.setEntryTime(LocalDateTime.now());
        }
        allocatedSpot.assignVehicle(vehicle);

        ParkingTicket ticket = new ParkingTicket(vehicle, allocatedSpot);
        lastTicketSeq = Math.max(lastTicketSeq,ParkingTicket.getTotalIssuedCount());
        activeTickets.put(ticket.getTicketId(),ticket);
        return ticket;
    }

    public double processExit(String ticketId, PaymentProcessor processor) throws InvalidTicketException 
    {
        if (processor == null) 
        {
            throw new IllegalArgumentException("PaymentProcessor must not be null.");
        }
        ParkingTicket ticket = findTicketById(ticketId);
        if (ticket == null || ticket.isPaid()) 
        {
            throw new InvalidTicketException("Invalid or already settled ticket ID: " + ticketId);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime exitTime = now.isBefore(ticket.getIssueTime()) ? ticket.getIssueTime() : now;
        double amount = ticket.calculateFee(exitTime);

        if (!processor.processPayment(amount)) 
        {
            throw new IllegalStateException("Payment failed via " + processor.getMethodName() + " for ticket " + ticketId + ".");
        }

        ticket.completePayment(exitTime, amount);
        ticket.getSpot().removeVehicle();
        activeTickets.remove(ticket.getTicketId());
        return amount;
    }

    public void restoreCounter() 
    {
        ParkingTicket.syncCounter(lastTicketSeq);
    }

    public String getStatusSummary() 
    {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(name).append(" Status (Active Tickets: ")
          .append(activeTickets.size()).append(") ===\n");
        for (ParkingFloor floor : floors) 
        {
            sb.append("  Floor ").append(floor.getFloorNumber())
              .append(" -> COMPACT avail: ").append(floor.getAvailableCount(SpotType.COMPACT))
              .append(", REGULAR avail: ").append(floor.getAvailableCount(SpotType.REGULAR))
              .append('\n');
        }
        return sb.toString();
    }

    private boolean isVehicleParked(String licensePlate) 
    {
        if (licensePlate == null) 
        {
            return false;
        }
        String target = licensePlate.trim().toUpperCase();
        for (ParkingTicket ticket : activeTickets.values()) 
        {
            Vehicle v = ticket.getVehicle();
            if (v != null && v.getLicensePlate().equals(target)) 
            {
                return true;
            }
        }
        return false;
    }

    private ParkingTicket findTicketById(String ticketId) 
    {
        if (ticketId == null || ticketId.trim().isEmpty()) 
        {
            return null;
        }
        return activeTickets.get(ticketId.trim());
    }

    public String getName()
    {
        return name;
    }

    // Read-only views for the Swing frontend (callers cannot modify the internal collections).
    public List<ParkingFloor> getFloors()
    {
        return Collections.unmodifiableList(floors);
    }

    public Collection<ParkingTicket> getActiveTickets()
    {
        return Collections.unmodifiableCollection(activeTickets.values());
    }
}
