package Entities;

import java.time.LocalDateTime;

public class Ticket {
    final int ticketId;
    final  int spotId;
    final int vehicleId;
    static int counter=10000;

    final LocalDateTime entryTime;
    LocalDateTime exitTime;

    public Ticket(int spotId, int vehicleId) {
        this.ticketId =counter++;
        this.spotId = spotId;
        this.vehicleId = vehicleId;
        this.entryTime = LocalDateTime.now();
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }



    public int getVehicleId() {
        return vehicleId;
    }

    public int getSpotId() {
        return spotId;
    }

    public int getTicketId() {
        return ticketId;
    }
}
