import java.awt.Component;
import java.io.IOException;
import javax.swing.JOptionPane;

// Turns backend exceptions into friendly messages, so the application never crashes on a bad input.
final class ErrorDialogs
{
    private ErrorDialogs() {}

    static void show(Component parent, Exception ex)
    {
        String title;
        String message;
        if (ex instanceof ParkingFullException e)
        {
            title = Text.ERR_FULL_TITLE.get();
            message = Text.ERR_FULL.get() + "\n" + Text.ERR_CODE.get(e.getErrorCode());
        }
        else if (ex instanceof DuplicateVehicleException e)
        {
            title = Text.ERR_DUP_TITLE.get();
            message = Text.ERR_DUP.get() + "\n" + Text.ERR_CODE.get(e.getErrorCode());
        }
        else if (ex instanceof InvalidTicketException e)
        {
            title = Text.ERR_TICKET_TITLE.get();
            message = Text.ERR_TICKET.get() + "\n" + Text.ERR_CODE.get(e.getErrorCode());
        }
        else if (ex instanceof IllegalStateException)
        {
            title = Text.ERR_PAY_TITLE.get();
            message = Text.ERR_PAY.get();
        }
        else if (ex instanceof NumberFormatException)
        {
            title = Text.ERR_INPUT_TITLE.get();
            message = Text.ERR_NUMBER.get();
        }
        else if (ex instanceof IllegalArgumentException)
        {
            title = Text.ERR_INPUT_TITLE.get();
            message = Text.ERR_INPUT.get();
        }
        else if (ex instanceof IOException || ex instanceof ClassNotFoundException)
        {
            title = Text.ERR_FILE_TITLE.get();
            message = Text.ERR_FILE.get();
        }
        else
        {
            title = Text.ERR_OTHER_TITLE.get();
            message = Text.ERR_OTHER.get();
        }
        String detail = ex.getMessage() != null ? "\n\n(" + ex.getMessage() + ")" : "";
        JOptionPane.showMessageDialog(parent, message + detail, title, JOptionPane.WARNING_MESSAGE);
    }
}
