import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.border.TitledBorder;

// Main window: header summary, lot map (left), entry/exit tabs (right), activity log (bottom).
public class MainFrame extends JFrame implements ParkingLotModel.Listener, I18n.Listener
{
    private final ParkingLotModel model;
    private final JLabel titleLabel = new JLabel();
    private final JLabel summaryLabel = new JLabel();
    private final JButton languageButton = new JButton();
    private final DefaultListModel<String> logItems = new DefaultListModel<>();
    private final TitledBorder logBorder = BorderFactory.createTitledBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER), "");
    private final JMenu fileMenu = new JMenu();
    private final JMenu demoMenu = new JMenu();
    private final JMenuItem saveItem = new JMenuItem();
    private final JMenuItem loadItem = new JMenuItem();
    private final JMenuItem seedItem = new JMenuItem();
    private final ParkingMapPanel mapPanel;
    private final ExitPanel exitPanel;
    private final JTabbedPane tabs = new JTabbedPane();
    private File lastFile = new File("parking-lot.dat");

    public MainFrame(ParkingLotModel model)
    {
        this.model = model;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BACKGROUND);

        mapPanel = new ParkingMapPanel(model, this::onSpotClicked);
        exitPanel = new ExitPanel(model);
        EntryPanel entryPanel = new EntryPanel(model, ticket -> mapPanel.highlight(ticket.getSpot().getSpotId()));

        tabs.addTab("", entryPanel);
        tabs.addTab("", exitPanel);
        tabs.setPreferredSize(new Dimension(360, 0));

        JScrollPane mapScroll = new JScrollPane(mapPanel);
        mapScroll.setBorder(null);
        mapScroll.getVerticalScrollBar().setUnitIncrement(16);

        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(mapScroll, BorderLayout.CENTER);
        add(tabs, BorderLayout.EAST);
        add(buildLog(), BorderLayout.SOUTH);
        setJMenuBar(buildMenu());

        model.addListener(this);
        I18n.addListener(this);
        languageChanged();
        setSize(1120, 760);
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader()
    {
        titleLabel.setFont(Theme.font(Font.BOLD, 22));
        titleLabel.setForeground(Theme.TEXT);
        summaryLabel.setFont(Theme.font(Font.PLAIN, 14));
        summaryLabel.setForeground(Theme.MUTED);
        languageButton.setFocusable(false);
        languageButton.addActionListener(e -> I18n.toggle());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        right.add(summaryLabel);
        right.add(languageButton);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        header.add(titleLabel, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JScrollPane buildLog()
    {
        JList<String> list = new JList<>(logItems);
        list.setFont(Theme.font(Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(0, 120));
        scroll.setBorder(logBorder);
        return scroll;
    }

    private JMenuBar buildMenu()
    {
        saveItem.addActionListener(e -> saveLot());
        loadItem.addActionListener(e -> loadLot());
        seedItem.addActionListener(e -> model.seedDemo());
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        demoMenu.add(seedItem);

        JMenuBar bar = new JMenuBar();
        bar.add(fileMenu);
        bar.add(demoMenu);
        return bar;
    }

    private void onSpotClicked(ParkingSpot spot)
    {
        ParkingTicket ticket = model.findTicketBySpot(spot);
        if (ticket != null)
        {
            mapPanel.highlight(spot.getSpotId());
            tabs.setSelectedComponent(exitPanel);
            exitPanel.selectTicket(ticket.getTicketId());
        }
    }

    private void saveLot()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(lastFile);
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            try
            {
                lastFile = chooser.getSelectedFile();
                model.save(lastFile);
            }
            catch (Exception ex)
            {
                ErrorDialogs.show(this, ex);
            }
        }
    }

    private void loadLot()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(lastFile);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            try
            {
                lastFile = chooser.getSelectedFile();
                model.load(lastFile);
            }
            catch (Exception ex)
            {
                ErrorDialogs.show(this, ex);
            }
        }
    }

    @Override
    public void lotChanged()
    {
        titleLabel.setText(model.getLot().getName());
        summaryLabel.setText(Text.SUMMARY.get(
            model.countAvailable(SpotType.COMPACT), model.countSpots(SpotType.COMPACT),
            model.countAvailable(SpotType.REGULAR), model.countSpots(SpotType.REGULAR),
            model.getLot().getActiveTickets().size()));
        logItems.clear();
        for (String line : model.getActivityLog())
        {
            logItems.addElement(line);
        }
    }

    @Override
    public void languageChanged()
    {
        setTitle(Text.APP_TITLE.get());
        languageButton.setText(Text.LANG_TOGGLE.get());
        fileMenu.setText(Text.MENU_FILE.get());
        saveItem.setText(Text.MENU_SAVE.get());
        loadItem.setText(Text.MENU_LOAD.get());
        demoMenu.setText(Text.MENU_DEMO.get());
        seedItem.setText(Text.MENU_SEED.get());
        tabs.setTitleAt(0, Text.TAB_ENTRY.get());
        tabs.setTitleAt(1, Text.TAB_EXIT.get());
        logBorder.setTitle(Text.LOG_TITLE.get());
        lotChanged(); // summary and activity log are rendered in the new language
        repaint();
    }
}
