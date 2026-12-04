package Entities.calculateBillStrategy;

import Entities.Ticket;
import Entities.Vehicle;
import Entities.VehicleType;

import java.time.Duration;
import java.util.Map;

public class simpleCalculationBillStrategy  implements CalculateBillStrategy {
    @Override
    public int calculateBill(Ticket ticket, Map<Integer, Vehicle> vehicleRegistry) {
        //some business logic
        Vehicle vehicleToCalculateBill= vehicleRegistry.get(ticket.getVehicleId());

        Duration duration = Duration.between(
                ticket.getEntryTime(),
                ticket.getExitTime()
        );

        long minutes = duration.toMinutes();

        if(vehicleToCalculateBill.getType()== VehicleType.CAR){

            return 2*(int)minutes;
        }
        return (int)minutes;
    }
}
