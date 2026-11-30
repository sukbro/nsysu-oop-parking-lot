import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JTextField;

public class CashPaymentForm extends PaymentForm
{
    private final JLabel amountLabel = new JLabel();
    private final JTextField amountField = new JTextField();
    private CashPayment lastPayment;

    public CashPaymentForm()
    {
        setOpaque(false);
        setLayout(new GridLayout(0, 1, 0, 4));
        add(amountLabel);
        add(amountField);
        languageChanged();
    }

    @Override
    public String title()
    {
        return Text.PAY_CASH.get();
    }

    @Override
    public PaymentProcessor createProcessor()
    {
        lastPayment = new CashPayment(Double.parseDouble(amountField.getText().trim()));
        return lastPayment;
    }

    @Override
    public void onFeeQuoted(double fee)
    {
        amountField.setText(String.valueOf((int) fee));
    }

    @Override
    public String receiptNote()
    {
        return lastPayment == null ? "" : Text.PAY_CHANGE.get((int) lastPayment.getChange());
    }

    @Override
    public void reset()
    {
        amountField.setText("");
        lastPayment = null;
    }

    @Override
    public void languageChanged()
    {
        amountLabel.setText(Text.PAY_CASH_AMOUNT.get());
    }
}
