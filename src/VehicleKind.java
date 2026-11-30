// Vehicle types offered in the UI. Each constant overrides create() (constant-specific methods),
// so the UI never needs an if/else to decide which Vehicle subclass to instantiate.
public enum VehicleKind
{
    CAR(Text.VEHICLE_CAR)
    {
        @Override
        public Vehicle create(String plate)
        {
            return new Car(plate);
        }
    },
    MOTORCYCLE(Text.VEHICLE_MOTORCYCLE)
    {
        @Override
        public Vehicle create(String plate)
        {
            return new Motorcycle(plate);
        }
    };

    private final Text name;

    VehicleKind(Text name)
    {
        this.name = name;
    }

    public abstract Vehicle create(String plate);

    // Rate comes from the backend subclass itself, so the UI never duplicates pricing rules.
    public double hourlyRate()
    {
        return create("RATE").getHourlyRate();
    }

    public static VehicleKind of(Vehicle vehicle)
    {
        return vehicle instanceof Motorcycle ? MOTORCYCLE : CAR;
    }

    public Text text()
    {
        return name;
    }

    public String label()
    {
        return name.get();
    }

    @Override
    public String toString()
    {
        return Text.VEHICLE_WITH_RATE.get(label(), (int) hourlyRate());
    }
}
