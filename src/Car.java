//  Concrete vehicle subclass representing a passenger car.
public class Car extends Vehicle 
{
    public Car(String licensePlate) 
    {
        super(licensePlate);
    }

    @Override
    public double getHourlyRate() 
    {
        return 40.0;
    }

    @Override
    public SpotType getRequiredSpotType() 
    {
        return SpotType.REGULAR;
    }
}
