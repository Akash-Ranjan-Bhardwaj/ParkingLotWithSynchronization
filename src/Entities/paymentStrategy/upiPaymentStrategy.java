package Entities.paymentStrategy;

import Entities.Ticket;
import Entities.calculateBillStrategy.CalculateBillStrategy;

public class upiPaymentStrategy implements PaymentStrategy , Refundable {

    @Override
    public boolean pay() {
        System.out.println("Paying via : upi");
        return true;
    }

    @Override
    public boolean refund(int amount) {
        System.out.println("Refunding via : upi");
        return true;
    }
}
