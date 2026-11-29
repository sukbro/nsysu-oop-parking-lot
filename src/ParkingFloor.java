import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Represents one floor of the parking lot that owns its ParkingSpot instances (composition).
public class ParkingFloor implements Serializable 
{
    private final int floorNumber;
    private final List<ParkingSpot> spots;

    public ParkingFloor(int floorNumber,int compactCap,int regularCap) 
    {
        if (floorNumber <= 0) 
        {
            throw new IllegalArgumentException("Floor number must be positive.");
        }
        if (compactCap < 0 || regularCap < 0 || (compactCap + regularCap) == 0) 
        {
            throw new IllegalArgumentException("A floor must contain at least one parking spot.");
        }
        this.floorNumber = floorNumber;
        this.spots = new ArrayList<>();

        // Composition: ParkingSpot instances are created and owned internally by ParkingFloor.
        for (int i = 1;i <= compactCap;i++) 
        {
            spots.add(new ParkingSpot("F" + floorNumber + "-C" + i,SpotType.COMPACT));
        }
        for (int i = 1;i <= regularCap;i++) 
        {
            spots.add(new ParkingSpot("F" + floorNumber + "-R" + i,SpotType.REGULAR));
        }
    }

    public ParkingSpot findAvailableSpot(Vehicle vehicle) 
    {
        if (vehicle == null) 
        {
            throw new IllegalArgumentException("Vehicle must not be null.");
        }
        SpotType preferred = vehicle.getRequiredSpotType();
        for (ParkingSpot spot : spots) 
        {
            if (spot.getSpotType() == preferred && spot.canFitVehicle(vehicle)) 
            {
                return spot;
            }
        }
        for (ParkingSpot spot : spots) 
        {
            if (spot.canFitVehicle(vehicle)) 
            {
                return spot;
            }
        }
        return null;
    }

    public int getAvailableCount(SpotType type) 
    {
        if (type == null) 
        {
            throw new IllegalArgumentException("SpotType must not be null.");
        }
        int count = 0;
        for (ParkingSpot spot : spots) 
        {
            if (spot.getSpotType() == type && spot.isAvailable()) 
            {
                count++;
            }
        }
        return count;
    }

    public int getFloorNumber() 
    {
        return floorNumber;
    }

    public List<ParkingSpot> getSpots() 
    {
        return Collections.unmodifiableList(spots);
    }
}
