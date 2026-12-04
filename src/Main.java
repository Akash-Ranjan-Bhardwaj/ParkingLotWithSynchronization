import Entities.*;
import Entities.calculateBillStrategy.simpleCalculationBillStrategy;
import Entities.paymentStrategy.upiPaymentStrategy;
import Entities.service.ParkingMangerService;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("----------------------------------------------");
        //creating objects in bototm up approach spot->floor->lot and then strategy and then injecting
        //them into mangerService

        ParkingMangerService parkingManger = getManger();

        //creating vehicle and parking them though manger
        Vehicle car1 = new Vehicle(111, "red", VehicleType.CAR);
        Vehicle car2 = new Vehicle(112, "blue", VehicleType.CAR);
        Vehicle Bike1 = new Vehicle(113, "green", VehicleType.BIKE);
        parkingManger.registerVehicle(car1);
        parkingManger.registerVehicle(car2);
        parkingManger.registerVehicle(Bike1);

        try {
            //this line can throw invalidStateException
            int ticketId = parkingManger.park(car1.getVehicleId());
            System.out.println("Vehicle ID: " + car1.getVehicleId() + " parked and ticket ID: " + ticketId);

            boolean paymentSuccessFull = parkingManger.unPark(ticketId);

            System.out.println("Parking Manger Parking Lot: " + ticketId + " ticket Id unparked and payment successFul");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }


        System.out.println("----------------------------------------------");

        int ticketId2 = parkingManger.park(car2.getVehicleId());
        System.out.println("vehicleId " + car2.getVehicleId() + " parked and ticket ID: " + ticketId2);

    }

    private static ParkingMangerService getManger() {
        ParkingSpot sp1 = new ParkingSpot(11, ParkingType.CAR);
        ParkingSpot sp2 = new ParkingSpot(12, ParkingType.CAR);
        ParkingSpot sp3 = new ParkingSpot(13, ParkingType.CAR);
        ParkingSpot sp4 = new ParkingSpot(14, ParkingType.CAR);

        ParkingFloor pf1 = new ParkingFloor(21, new ArrayList<>(List.of(sp1, sp2, sp3, sp4)));

        ParkingLot pl1 = new ParkingLot(31, new ArrayList<>(List.of(pf1)));

        ParkingMangerService parkingManger = new ParkingMangerService("MangerJi", new ArrayList<>(List.of(pf1)), new simpleCalculationBillStrategy(), new upiPaymentStrategy());
        return parkingManger;
    }
}
