// Checked exception thrown when attempting to park a vehicle already inside the lot.
public class DuplicateVehicleException extends Exception 
{
    private final int errorCode;

    public DuplicateVehicleException(String message) 
    {
        super(message);
        this.errorCode = 1003;
    }

    public int getErrorCode() 
    {
        return errorCode;
    }
}
