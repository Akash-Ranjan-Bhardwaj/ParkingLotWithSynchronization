package Entities;

public class Vehicle {
    int vehicleId;
    String color;
    VehicleType type;

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public VehicleType getType() {
        return type;
    }

    public void setType(VehicleType type) {
        this.type = type;
    }

    public Vehicle(int vehicleId, String color, VehicleType type) {
        this.vehicleId = vehicleId;
        this.color = color;
        this.type = type;
    }
}
