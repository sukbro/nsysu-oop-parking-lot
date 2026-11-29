// Checked exception thrown when no compatible parking spot is available.
public class ParkingFullException extends Exception 
{
    private final int errorCode;

    public ParkingFullException(String message) 
    {
        super(message);
        this.errorCode = 1001;
    }

    public int getErrorCode() 
    {
        return errorCode;
    }
}
