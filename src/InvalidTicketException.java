// Checked exception thrown when a ticket ID is missing, invalid, or already settled.
public class InvalidTicketException extends Exception 
{
    private final int errorCode;

    public InvalidTicketException(String message) 
    {
        super(message);
        this.errorCode = 1002;
    }

    public int getErrorCode() 
    {
        return errorCode;
    }
}
