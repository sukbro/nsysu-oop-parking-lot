import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Draws every floor of the lot as a grid of SpotTiles, rebuilt whenever the model changes.
public class ParkingMapPanel extends JPanel implements ParkingLotModel.Listener, I18n.Listener
{
    private static final int COLUMNS = 5;

    private final ParkingLotModel model;
    private final Consumer<ParkingSpot> onSpotClicked;
    private String highlightedSpotId;

    public ParkingMapPanel(ParkingLotModel model, Consumer<ParkingSpot> onSpotClicked)
    {
        this.model = model;
        this.onSpotClicked = onSpotClicked;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        model.addListener(this);
        I18n.addListener(this);
        lotChanged();
    }

    public void highlight(String spotId)
    {
        highlightedSpotId = spotId;
        lotChanged();
    }

    @Override
    public void languageChanged()
    {
        lotChanged();
    }

    @Override
    public void lotChanged()
    {
        removeAll();
        for (ParkingFloor floor : model.getLot().getFloors())
        {
            add(buildFloor(floor));
        }
        revalidate();
        repaint();
    }

    private JPanel buildFloor(ParkingFloor floor)
    {
        JLabel title = new JLabel(Text.FLOOR_TITLE.get(floor.getFloorNumber(),
            floor.getAvailableCount(SpotType.COMPACT), floor.getAvailableCount(SpotType.REGULAR)));
        title.setFont(Theme.font(Font.BOLD, 15));
        title.setForeground(Theme.TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 2, 8, 0));

        JPanel grid = new JPanel(new GridLayout(0, COLUMNS, 6, 6));
        grid.setOpaque(false);
        for (ParkingSpot spot : floor.getSpots())
        {
            grid.add(new SpotTile(spot, spot.getSpotId().equals(highlightedSpotId), onSpotClicked));
        }

        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Theme.SURFACE);
        section.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 12, 0, Theme.BACKGROUND),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12))));
        section.add(title, BorderLayout.NORTH);
        section.add(grid, BorderLayout.CENTER);
        section.setAlignmentX(LEFT_ALIGNMENT);
        section.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, section.getPreferredSize().height));
        return section;
    }
}
