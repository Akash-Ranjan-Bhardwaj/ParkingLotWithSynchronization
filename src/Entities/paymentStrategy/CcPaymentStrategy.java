package Entities.paymentStrategy;

public class CcPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean pay() {
        System.out.println("paying via Credit Card");
        return true;
    }
}
