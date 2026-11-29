import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

// Represents a parking ticket aggregating a Vehicle and a ParkingSpot.
public class ParkingTicket implements Serializable 
{
    private static int ticketCounter = 0;

    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final LocalDateTime issueTime;
    private LocalDateTime exitTime;
    private double fee;
    private boolean isPaid;

    public ParkingTicket(Vehicle vehicle, ParkingSpot spot) 
    {
        if (vehicle == null) 
        {
            throw new IllegalArgumentException("Vehicle must not be null.");
        }
        if (spot == null) 
        {
            throw new IllegalArgumentException("ParkingSpot must not be null.");
        }
        ticketCounter++;
        this.ticketId = String.format("TKT-%04d",ticketCounter);
        this.vehicle = vehicle;
        this.spot = spot;
        this.issueTime = vehicle.getEntryTime() != null ? vehicle.getEntryTime() : LocalDateTime.now();
        this.exitTime = null;
        this.fee = 0.0;
        this.isPaid = false;
    }

    public double calculateFee(LocalDateTime exitTime) 
    {
        if (exitTime == null) 
        {
            throw new IllegalArgumentException("Exit time must not be null.");
        }
        long minutes = Duration.between(issueTime, exitTime).toMinutes();
        if (minutes < 0) 
        {
            throw new IllegalArgumentException("Exit time cannot precede issue time.");
        }
        long billableHours = Math.max(1L,(minutes + 59L) / 60L);
        return billableHours * vehicle.getHourlyRate();
    }

    public void completePayment(LocalDateTime exitTime,double amount) 
    {
        if (isPaid) 
        {
            throw new IllegalStateException("Ticket " + ticketId + " is already paid.");
        }
        if (exitTime == null) 
        {
            throw new IllegalArgumentException("Exit time must not be null.");
        }
        if (amount < 0.0) 
        {
            throw new IllegalArgumentException("Payment amount cannot be negative.");
        }
        this.exitTime = exitTime;
        this.fee = amount;
        this.isPaid = true;
    }

    public static int getTotalIssuedCount() 
    {
        return ticketCounter;
    }
    
    // Updates ticketCounter to minSeq only if minSeq is greater, ensuring the sequence never moves backward.
    public static void syncCounter(int minSeq) 
    {
        if (minSeq > ticketCounter) 
        {
            ticketCounter = minSeq;
        }
    }

    public String getTicketId() 
    {
        return ticketId;
    }

    public Vehicle getVehicle() 
    {
        return vehicle;
    }

    public ParkingSpot getSpot() 
    {
        return spot;
    }

    public LocalDateTime getIssueTime() 
    {
        return issueTime;
    }

    public LocalDateTime getExitTime() 
    {
        return exitTime;
    }

    public double getFee() 
    {
        return fee;
    }

    public boolean isPaid() 
    {
        return isPaid;
    }
}
