import java.io.Serializable;

// Represents a single parking spot that can hold at most one compatible vehicle (0..1 aggregation).
public class ParkingSpot implements Serializable 
{
    private final String spotId;
    private final SpotType spotType;
    private Vehicle parkedVehicle;

    public ParkingSpot(String spotId,SpotType spotType) 
    {
        if (spotId == null || spotId.trim().isEmpty()) 
        {
            throw new IllegalArgumentException("Spot ID must not be null or blank.");
        }
        if (spotType == null) 
        {
            throw new IllegalArgumentException("Spot type must not be null.");
        }
        this.spotId = spotId.trim();
        this.spotType = spotType;
        this.parkedVehicle = null;
    }

    public boolean isAvailable() 
    {
        return parkedVehicle == null;
    }

    public boolean canFitVehicle(Vehicle vehicle) 
    {
        if (vehicle == null || !isAvailable()) 
        {
            return false;
        }
        SpotType required = vehicle.getRequiredSpotType();
        if (required == SpotType.COMPACT) 
        {
            return spotType == SpotType.COMPACT || spotType == SpotType.REGULAR;
        }
        return spotType == required;
    }

    public void assignVehicle(Vehicle vehicle) 
    {
        if (vehicle == null) 
        {
            throw new IllegalArgumentException("Cannot assign a null vehicle.");
        }
        if (!isAvailable()) 
        {
            throw new IllegalStateException("Spot " + spotId + " is already occupied.");
        }
        if (!canFitVehicle(vehicle)) 
        {
            throw new IllegalArgumentException("Vehicle " + vehicle.getLicensePlate() + " does not fit in spot " + spotId + " (" + spotType + ").");
        }
        this.parkedVehicle = vehicle;
    }

    public Vehicle removeVehicle() 
    {
        Vehicle removed = this.parkedVehicle;
        this.parkedVehicle = null;
        return removed;
    }

    public String getSpotId() 
    {
        return spotId;
    }

    public SpotType getSpotType() 
    {
        return spotType;
    }

    public Vehicle getParkedVehicle() 
    {
        return parkedVehicle;
    }
}
