import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

// Abstract base class representing a vehicle that can enter and park in the lot.
public abstract class Vehicle implements Serializable 
{
    private final String licensePlate;
    private LocalDateTime entryTime;

    // Constructs a vehicle with a validated non-blank license plate.
    public Vehicle(String licensePlate) 
    {
        if (licensePlate == null || licensePlate.trim().isEmpty()) 
        {
            throw new IllegalArgumentException("License plate must not be null or blank.");
        }
        this.licensePlate = licensePlate.trim().toUpperCase();
    }

    public String getLicensePlate() 
    {
        return licensePlate;
    }

    public LocalDateTime getEntryTime() 
    {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) 
    {
        this.entryTime = entryTime;
    }

    public abstract double getHourlyRate();
    public abstract SpotType getRequiredSpotType();

    @Override
    public boolean equals(Object obj) 
    {
        if (this == obj) 
        {
            return true;
        }
        if (!(obj instanceof Vehicle)) 
        {
            return false;
        }
        Vehicle other = (Vehicle)obj;
        return Objects.equals(this.licensePlate,other.licensePlate);
    }

    @Override
    public int hashCode() 
    {
        return Objects.hash(licensePlate);
    }

    @Override
    public String toString() 
    {
        return getClass().getSimpleName() + "[" + licensePlate + "]";
    }
}
