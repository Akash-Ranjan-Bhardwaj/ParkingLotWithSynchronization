package Entities;

import java.util.List;

public class ParkingLot {
    int parkingLotId;
    List<ParkingFloor> parkingFloorList;


    public List<ParkingFloor> getParkingFloorList() {
        return parkingFloorList;
    }

    public void setParkingFloorList(List<ParkingFloor> parkingFloorList) {
        this.parkingFloorList = parkingFloorList;
    }

    public int parkingLotId() {
        return parkingLotId;
    }

    public void setParkingSpotID(int parkingLotId) {
        this.parkingLotId = parkingLotId;
    }

    public ParkingLot(int parkingLotId, List<ParkingFloor> parkingFloorList) {
        this.parkingLotId = parkingLotId;
        this.parkingFloorList = parkingFloorList;
    }
}
