import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;
import javax.swing.UIManager;

// Shared colors and fonts so every view looks consistent (one place to change the look).
final class Theme
{
    static final Color BACKGROUND = new Color(0xF4F5F7);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(0xDDE1E6);
    static final Color TEXT = new Color(0x1F2933);
    static final Color MUTED = new Color(0x6B7280);
    static final Color ACCENT = new Color(0x2563EB);
    static final Color SUCCESS = new Color(0x15803D);
    static final Color DANGER = new Color(0xB91C1C);

    static final Color COMPACT_FREE = new Color(0xE6F4EA);
    static final Color REGULAR_FREE = new Color(0xE8F0FE);
    static final Color OCCUPIED = new Color(0x334155);
    static final Color HIGHLIGHT = new Color(0xF59E0B);

    private static String family = Font.DIALOG;

    private Theme() {}

    // Picks a font that can display Traditional Chinese on both Windows and macOS.
    static void install()
    {
        List<String> installed = Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String candidate : new String[] {"Microsoft JhengHei UI", "Microsoft JhengHei", "PingFang TC", "Heiti TC"})
        {
            if (installed.contains(candidate))
            {
                family = candidate;
                break;
            }
        }
        Font base = font(Font.PLAIN, 14);
        for (Object key : UIManager.getLookAndFeelDefaults().keySet())
        {
            if (key.toString().endsWith(".font"))
            {
                UIManager.put(key, base);
            }
        }
    }

    static Font font(int style, int size)
    {
        return new Font(family, style, size);
    }

    static String spotTypeLabel(SpotType type)
    {
        return (type == SpotType.COMPACT ? Text.SPOT_COMPACT : Text.SPOT_REGULAR).get();
    }
}
