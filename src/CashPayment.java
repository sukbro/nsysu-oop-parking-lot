// Concrete PaymentProcessor implementation for cash payments.
public class CashPayment implements PaymentProcessor 
{
    private final double cashTendered;
    private double change;

    public CashPayment(double cashTendered) 
    {
        if (cashTendered < 0.0) 
        {
            throw new IllegalArgumentException("Cash tendered cannot be negative.");
        }
        this.cashTendered = cashTendered;
        this.change = 0.0;
    }

    @Override
    public boolean processPayment(double amount) 
    {
        if (amount < 0.0 || cashTendered < amount) 
        {
            this.change = 0.0;
            return false;
        }
        this.change = cashTendered - amount;
        return true;
    }

    @Override
    public String getMethodName() 
    {
        return "Cash";
    }

    public double getChange() 
    {
        return change;
    }
}
