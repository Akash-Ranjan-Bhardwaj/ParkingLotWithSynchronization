package Entities;

public class ParkingSpot {

    private final int parkingSpotId;
    private final ParkingType parkingType;

    private ParkingState state;
    private long activeReservationId = -1;

    public ParkingSpot(int parkingSpotId, ParkingType parkingType) {
        this.parkingSpotId = parkingSpotId;
        this.parkingType = parkingType;
        this.state = ParkingState.AVAILABLE;
    }

    public synchronized boolean reserve(long reservationId) {

        if (state != ParkingState.AVAILABLE) {
            return false;
        }

        state = ParkingState.RESERVED;
        activeReservationId = reservationId;

        return true;
    }

    public synchronized boolean book(long reservationId) {

        if (state != ParkingState.RESERVED || activeReservationId != reservationId) {
            return false;
        }

        state = ParkingState.BOOKED;
        activeReservationId = -1;

        return true;
    }

    public synchronized boolean cancelReservation(long reservationId) {

        if (state != ParkingState.RESERVED || activeReservationId != reservationId) {
            return false;
        }

        state = ParkingState.AVAILABLE;
        activeReservationId = -1;

        return true;
    }

    public synchronized boolean release() {

        if (state != ParkingState.BOOKED) {
            return false;
        }

        state = ParkingState.AVAILABLE;
        activeReservationId = -1;

        return true;
    }

    public int getParkingSpotID() {
        return parkingSpotId;
    }

    public ParkingType getParkingType() {
        return parkingType;
    }

    public synchronized ParkingState getState() {
        return state;
    }
}