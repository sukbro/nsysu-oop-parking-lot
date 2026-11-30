import javax.swing.JPanel;

// Abstract payment form. Each subclass collects its own input and builds the matching backend
// PaymentProcessor, mirroring the backend's CashPayment / CreditCardPayment polymorphism.
public abstract class PaymentForm extends JPanel implements I18n.Listener
{
    protected PaymentForm()
    {
        I18n.addListener(this);
    }

    // Name shown on the payment-method selector (in the current language).
    public abstract String title();

    // Builds the processor from the user's input; throws IllegalArgumentException on bad input.
    public abstract PaymentProcessor createProcessor();

    // Hook called when a fee is quoted; subclasses may react (e.g. cash pre-fills the amount).
    public void onFeeQuoted(double fee) {}

    // Extra line for the receipt after a successful payment (e.g. change for cash).
    public String receiptNote()
    {
        return "";
    }

    public abstract void reset();
}
