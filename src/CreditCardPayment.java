// Concrete PaymentProcessor implementation for credit card payments.

public class CreditCardPayment implements PaymentProcessor 
{
    private final String cardNumber;
    private final String holderName;

    public CreditCardPayment(String cardNumber, String holderName) 
    {
        if (cardNumber == null || cardNumber.trim().isEmpty()) 
        {
            throw new IllegalArgumentException("Card number must not be null or blank.");
        }
        if (holderName == null || holderName.trim().isEmpty()) 
        {
            throw new IllegalArgumentException("Card holder name must not be null or blank.");
        }
        this.cardNumber = cardNumber.replaceAll("[\\s-]+","");
        this.holderName = holderName.trim();
    }

    @Override
    public boolean processPayment(double amount) 
    {
        if (amount < 0.0) 
        {
            return false;
        }
        return (cardNumber.length() >= 12 && cardNumber.chars().allMatch(Character::isDigit));
    }

    @Override
    public String getMethodName() 
    {
        String last4 = (cardNumber.length() >= 4) ? cardNumber.substring(cardNumber.length() - 4) : cardNumber;
        return "CreditCard (" + holderName + ", ****" + last4 + ")";
    }
}
