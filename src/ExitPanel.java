import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

// Exit screen: ticket ID -> fee quote -> choose a PaymentForm -> ParkingLot.processExit().
public class ExitPanel extends JPanel implements ParkingLotModel.Listener, I18n.Listener
{
    private final ParkingLotModel model;
    private final JLabel ticketLabel = new JLabel();
    private final JComboBox<String> ticketBox = new JComboBox<>();
    private final JButton quoteButton = new JButton();
    private final JLabel quoteLabel = new JLabel(" ");
    private final JLabel methodLabel = new JLabel();
    private final JButton payButton = new JButton();
    private final List<PaymentForm> forms = List.of(new CashPaymentForm(), new CardPaymentForm());
    private final List<JRadioButton> methodButtons = new ArrayList<>();
    private final CardLayout formCards = new CardLayout();
    private final JPanel formHolder = new JPanel(formCards);
    private PaymentForm currentForm = forms.get(0);
    private String quotedTicketId;

    public ExitPanel(ParkingLotModel model)
    {
        this.model = model;
        setLayout(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        ticketBox.setEditable(true); // typing a wrong ID demonstrates InvalidTicketException
        quoteButton.addActionListener(e -> quote());

        JPanel lookup = new JPanel(new GridLayout(0, 1, 0, 6));
        lookup.setOpaque(false);
        lookup.add(ticketLabel);
        lookup.add(ticketBox);
        lookup.add(quoteButton);

        quoteLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        // Payment method selector: one radio button per PaymentForm, no if/else on the type.
        JPanel methods = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        methods.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        formHolder.setOpaque(false);
        for (int i = 0; i < forms.size(); i++)
        {
            PaymentForm form = forms.get(i);
            String cardKey = String.valueOf(i); // language-independent key for CardLayout
            JRadioButton radio = new JRadioButton("", form == currentForm);
            radio.setOpaque(false);
            radio.addActionListener(e -> {
                currentForm = form;
                formCards.show(formHolder, cardKey);
            });
            group.add(radio);
            methods.add(radio);
            methodButtons.add(radio);

            JPanel topAligned = new JPanel(new BorderLayout()); // keeps short forms from stretching
            topAligned.setOpaque(false);
            topAligned.add(form, BorderLayout.NORTH);
            formHolder.add(topAligned, cardKey);
        }

        payButton.setFont(Theme.font(Font.BOLD, 15));
        payButton.addActionListener(e -> pay());

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        for (JPanel part : new JPanel[] {lookup, wrap(quoteLabel), wrap(methodLabel), methods, formHolder, wrap(payButton)})
        {
            part.setAlignmentX(LEFT_ALIGNMENT);
            body.add(part);
        }

        add(body, BorderLayout.NORTH);
        model.addListener(this);
        I18n.addListener(this);
        lotChanged();
        languageChanged();
    }

    private static JPanel wrap(java.awt.Component c)
    {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    // Called when a spot is clicked on the map.
    public void selectTicket(String ticketId)
    {
        ticketBox.setSelectedItem(ticketId);
        quote();
    }

    private String enteredTicketId()
    {
        Object item = ticketBox.getEditor().getItem();
        return item == null ? "" : item.toString().trim();
    }

    private void quote()
    {
        ParkingTicket ticket = model.findActiveTicket(enteredTicketId());
        if (ticket == null)
        {
            clearQuote();
            ErrorDialogs.show(this, new InvalidTicketException("No active ticket: " + enteredTicketId()));
            return;
        }
        quotedTicketId = ticket.getTicketId();
        double fee = renderQuote(ticket);
        for (PaymentForm form : forms)
        {
            form.onFeeQuoted(fee);
        }
    }

    private double renderQuote(ParkingTicket ticket)
    {
        LocalDateTime now = LocalDateTime.now();
        double fee = ticket.calculateFee(now);
        long minutes = Duration.between(ticket.getIssueTime(), now).toMinutes();
        Vehicle vehicle = ticket.getVehicle();
        quoteLabel.setText("<html>"
            + Text.LBL_PLATE.get() + "<b>" + vehicle.getLicensePlate() + "</b> (" + VehicleKind.of(vehicle).label() + ")<br>"
            + Text.LBL_SPOT.get() + ticket.getSpot().getSpotId() + "<br>"
            + Text.LBL_ENTRY.get() + ticket.getIssueTime().format(ParkingLotModel.TIME) + "<br>"
            + Text.EXIT_DURATION.get(minutes / 60, minutes % 60) + "<br>"
            + "<div style='font-size:16pt;color:#2563EB'><b>" + Text.EXIT_DUE.get((int) fee) + "</b></div></html>");
        return fee;
    }

    private void clearQuote()
    {
        quotedTicketId = null;
        quoteLabel.setText(" ");
    }

    private void pay()
    {
        String ticketId = enteredTicketId();
        try
        {
            PaymentProcessor processor = currentForm.createProcessor();
            double amount = model.checkout(ticketId, processor);
            String note = currentForm.receiptNote();
            JOptionPane.showMessageDialog(this,
                Text.EXIT_DONE_BODY.get(ticketId, (int) amount, processor.getMethodName()) + (note.isEmpty() ? "" : "\n" + note),
                Text.EXIT_DONE_TITLE.get(), JOptionPane.INFORMATION_MESSAGE);
            for (PaymentForm form : forms)
            {
                form.reset();
            }
            clearQuote();
        }
        catch (InvalidTicketException | IllegalArgumentException | IllegalStateException ex)
        {
            ErrorDialogs.show(this, ex);
        }
    }

    @Override
    public void lotChanged()
    {
        String typed = enteredTicketId();
        ticketBox.removeAllItems();
        for (ParkingTicket ticket : model.getLot().getActiveTickets())
        {
            ticketBox.addItem(ticket.getTicketId());
        }
        ticketBox.getEditor().setItem(model.findActiveTicket(typed) != null ? typed : "");
        if (quotedTicketId != null && model.findActiveTicket(quotedTicketId) == null)
        {
            clearQuote();
        }
    }

    @Override
    public void languageChanged()
    {
        ticketLabel.setText(Text.EXIT_TICKET.get());
        quoteButton.setText(Text.EXIT_QUOTE.get());
        methodLabel.setText(Text.EXIT_METHOD.get());
        payButton.setText(Text.EXIT_PAY.get());
        for (int i = 0; i < forms.size(); i++)
        {
            methodButtons.get(i).setText(forms.get(i).title());
        }
        ParkingTicket quoted = model.findActiveTicket(quotedTicketId);
        if (quoted != null)
        {
            renderQuote(quoted); // re-render only; keeps whatever amount the user typed
        }
    }
}
