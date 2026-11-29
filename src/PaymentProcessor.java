// Payment contract defining behavior for concrete payment processors.
public interface PaymentProcessor 
{
    boolean processPayment(double amount);
    String getMethodName();
}
