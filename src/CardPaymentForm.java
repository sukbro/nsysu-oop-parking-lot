import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JTextField;

public class CardPaymentForm extends PaymentForm
{
    private final JLabel cardNumberLabel = new JLabel();
    private final JLabel holderLabel = new JLabel();
    private final JTextField cardNumberField = new JTextField();
    private final JTextField holderField = new JTextField();

    public CardPaymentForm()
    {
        setOpaque(false);
        setLayout(new GridLayout(0, 1, 0, 4));
        add(cardNumberLabel);
        add(cardNumberField);
        add(holderLabel);
        add(holderField);
        languageChanged();
    }

    @Override
    public String title()
    {
        return Text.PAY_CARD.get();
    }

    @Override
    public PaymentProcessor createProcessor()
    {
        return new CreditCardPayment(cardNumberField.getText(), holderField.getText());
    }

    @Override
    public void reset()
    {
        cardNumberField.setText("");
        holderField.setText("");
    }

    @Override
    public void languageChanged()
    {
        cardNumberLabel.setText(Text.PAY_CARD_NUMBER.get());
        holderLabel.setText(Text.PAY_CARD_HOLDER.get());
    }
}
