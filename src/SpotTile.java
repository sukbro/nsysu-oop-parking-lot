import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JComponent;

// View of a single ParkingSpot. It only reads the spot's state and draws itself.
public class SpotTile extends JComponent
{
    private final ParkingSpot spot;
    private final boolean highlighted;

    public SpotTile(ParkingSpot spot, boolean highlighted, Consumer<ParkingSpot> onClick)
    {
        this.spot = spot;
        this.highlighted = highlighted;
        setPreferredSize(new Dimension(108, 76));
        Vehicle vehicle = spot.getParkedVehicle();
        if (vehicle != null)
        {
            setToolTipText(Text.TIP_OCCUPIED.get(vehicle.getLicensePlate()));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter()
            {
                @Override
                public void mouseClicked(MouseEvent e)
                {
                    onClick.accept(spot);
                }
            });
        }
        else
        {
            setToolTipText(Text.TIP_FREE.get(Theme.spotTypeLabel(spot.getSpotType())));
        }
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth() - 4;
        int h = getHeight() - 4;
        Vehicle vehicle = spot.getParkedVehicle();
        boolean occupied = vehicle != null;
        boolean compact = spot.getSpotType() == SpotType.COMPACT;

        g2.setColor(occupied ? Theme.OCCUPIED : (compact ? Theme.COMPACT_FREE : Theme.REGULAR_FREE));
        g2.fillRoundRect(2, 2, w, h, 12, 12);
        g2.setStroke(new BasicStroke(highlighted ? 3f : 1f));
        g2.setColor(highlighted ? Theme.HIGHLIGHT : Theme.BORDER);
        g2.drawRoundRect(2, 2, w, h, 12, 12);

        Color primary = occupied ? Color.WHITE : Theme.TEXT;
        Color secondary = occupied ? new Color(0xCBD5E1) : Theme.MUTED;

        g2.setFont(Theme.font(Font.PLAIN, 12));
        g2.setColor(secondary);
        g2.drawString(spot.getSpotId(), 12, 22);

        if (occupied)
        {
            g2.setFont(Theme.font(Font.BOLD, 15));
            g2.setColor(primary);
            g2.drawString(vehicle.getLicensePlate(), 12, 45);
            g2.setFont(Theme.font(Font.PLAIN, 12));
            g2.setColor(secondary);
            g2.drawString(VehicleKind.of(vehicle).label(), 12, 64);
        }
        else
        {
            g2.setFont(Theme.font(Font.BOLD, 14));
            g2.setColor(compact ? Theme.SUCCESS : Theme.ACCENT);
            g2.drawString(Text.SPOT_FREE.get(), 12, 45);
            g2.setFont(Theme.font(Font.PLAIN, 12));
            g2.setColor(secondary);
            g2.drawString((compact ? Text.SPOT_COMPACT_SHORT : Text.SPOT_REGULAR_SHORT).get(), 12, 64);
        }
        g2.dispose();
    }
}
