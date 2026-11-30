import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

// Entry screen: license plate + vehicle type -> ParkingLot.parkVehicle() -> shows the issued ticket.
public class EntryPanel extends JPanel implements I18n.Listener
{
    private static final int[] ENTRY_HOURS = {0, 1, 2, 3, 5};

    private final ParkingLotModel model;
    private final Consumer<ParkingTicket> onParked;
    private final JLabel plateLabel = new JLabel();
    private final JLabel kindLabel = new JLabel();
    private final JLabel entryTimeLabel = new JLabel();
    private final JTextField plateField = new JTextField();
    private final JComboBox<VehicleKind> kindBox = new JComboBox<>(VehicleKind.values());
    private final JComboBox<String> entryTimeBox = new JComboBox<>();
    private final JButton parkButton = new JButton();
    private final JLabel resultLabel = new JLabel(" ");
    private ParkingTicket lastTicket;

    public EntryPanel(ParkingLotModel model, Consumer<ParkingTicket> onParked)
    {
        this.model = model;
        this.onParked = onParked;
        setLayout(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setOpaque(false);
        form.add(plateLabel);
        form.add(plateField);
        form.add(kindLabel);
        form.add(kindBox);
        form.add(entryTimeLabel);
        form.add(entryTimeBox);

        parkButton.setFont(Theme.font(Font.BOLD, 15));
        parkButton.addActionListener(e -> park());
        plateField.addActionListener(e -> park());
        form.add(new JLabel(" "));
        form.add(parkButton);

        resultLabel.setVerticalAlignment(JLabel.TOP);
        resultLabel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        add(form, BorderLayout.NORTH);
        add(resultLabel, BorderLayout.CENTER);
        I18n.addListener(this);
        languageChanged();
    }

    private void park()
    {
        VehicleKind kind = (VehicleKind) kindBox.getSelectedItem();
        int hoursAgo = ENTRY_HOURS[entryTimeBox.getSelectedIndex()];
        try
        {
            lastTicket = model.park(kind, plateField.getText(), hoursAgo);
            showTicket();
            plateField.setText("");
            entryTimeBox.setSelectedIndex(0);
            onParked.accept(lastTicket);
        }
        catch (ParkingFullException | DuplicateVehicleException | IllegalArgumentException ex)
        {
            lastTicket = null;
            showTicket();
            ErrorDialogs.show(this, ex);
        }
        plateField.requestFocusInWindow();
    }

    private void showTicket()
    {
        if (lastTicket == null)
        {
            resultLabel.setText(" ");
            return;
        }
        resultLabel.setText("<html><div style='font-size:14pt;color:#15803D'><b>" + Text.ENTRY_SUCCESS.get() + "</b></div><br>"
            + Text.LBL_TICKET.get() + "<b>" + lastTicket.getTicketId() + "</b><br>"
            + Text.LBL_PLATE.get() + lastTicket.getVehicle().getLicensePlate() + "<br>"
            + Text.LBL_SPOT.get() + lastTicket.getSpot().getSpotId() + " (" + Theme.spotTypeLabel(lastTicket.getSpot().getSpotType()) + ")<br>"
            + Text.LBL_ENTRY.get() + lastTicket.getIssueTime().format(ParkingLotModel.TIME) + "</html>");
    }

    @Override
    public void languageChanged()
    {
        plateLabel.setText(Text.ENTRY_PLATE.get());
        kindLabel.setText(Text.ENTRY_KIND.get());
        entryTimeLabel.setText(Text.ENTRY_TIME.get());
        entryTimeLabel.setToolTipText(Text.ENTRY_TIME_TIP.get());
        parkButton.setText(Text.ENTRY_BUTTON.get());

        int selected = Math.max(0, entryTimeBox.getSelectedIndex());
        entryTimeBox.removeAllItems();
        for (int hours : ENTRY_HOURS)
        {
            entryTimeBox.addItem(hours == 0 ? Text.ENTRY_NOW.get() : Text.ENTRY_HOURS_AGO.get(hours));
        }
        entryTimeBox.setSelectedIndex(selected);
        kindBox.repaint(); // VehicleKind.toString() already follows the current language
        showTicket();
    }
}
