package Entities;

import java.util.List;

public class ParkingFloor {
    int parkingFloorId;
    List<ParkingSpot> parkingSpotList;

    public int getParkingFloorId() {
        return parkingFloorId;
    }

    public void setParkingFloorId(int parkingFloorId) {
        this.parkingFloorId = parkingFloorId;
    }

    public List<ParkingSpot> getParkingSpotList() {
        return parkingSpotList;
    }

    public void setParkingSpotList(List<ParkingSpot> parkingSpotList) {
        this.parkingSpotList = parkingSpotList;
    }

    public ParkingFloor(int parkingFloorId, List<ParkingSpot> parkingSpotList) {
        this.parkingFloorId = parkingFloorId;
        this.parkingSpotList = parkingSpotList;
    }
}
