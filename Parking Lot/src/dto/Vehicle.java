package dto;

import enums.VehicleType;

public class Vehicle {
    private String vehicleNumber;
    private VehicleType vehicleType;

    public Vehicle(String vehicleNumber, VehicleType vehicleType){
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
    }

    public String getVehicleNumber(){
        return this.vehicleNumber;
    }

    public VehicleType getVehicleType(){
        return this.vehicleType;
    }
}
