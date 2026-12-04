package Entities.calculateBillStrategy;

import Entities.Ticket;
import Entities.Vehicle;

import java.util.Map;

public interface CalculateBillStrategy {
    int calculateBill(Ticket ticket, Map<Integer, Vehicle> vehicleRegistry);
}
