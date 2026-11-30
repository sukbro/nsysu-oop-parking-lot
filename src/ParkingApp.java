import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Entry point of the Swing frontend. Builds the same lot as Main.java's demo and opens the window.
public class ParkingApp
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> {
            try
            {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            }
            catch (Exception ignored)
            {
                // Fall back to the default look and feel.
            }
            Theme.install();
            I18n.setLanguage(I18n.Language.ZH); // start in Chinese; the header button switches to English
            ParkingLot lot = new ParkingLot("NSYSU Smart Lot", 2, 4, 6);
            new MainFrame(new ParkingLotModel(lot)).setVisible(true);
        });
    }
}
