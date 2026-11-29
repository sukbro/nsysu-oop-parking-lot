// Concrete vehicle subclass representing a motorcycle.
public class Motorcycle extends Vehicle 
{
    public Motorcycle(String licensePlate) 
    {
        super(licensePlate);
    }

    @Override
    public double getHourlyRate() 
    {
        return 20.0;
    }

    @Override
    public SpotType getRequiredSpotType() 
    {
        return SpotType.COMPACT;
    }
}
