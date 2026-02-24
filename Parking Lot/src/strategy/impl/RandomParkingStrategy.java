package strategy.impl;

import entity.ParkingSpot;
import strategy.ParkingStrategy;

import java.util.List;

public class RandomParkingStrategy implements ParkingStrategy {
    @Override
    public ParkingSpot getSpot(List<ParkingSpot> parkingSpots) throws Exception {
        if(parkingSpots == null) {
            throw new Exception("No Available Parking Spots present");
        }
        parkingSpots = parkingSpots.stream().filter(parkingSpot -> !parkingSpot.getIsOccupied()).toList();
        if(parkingSpots.isEmpty()){
            throw new Exception("Parking spots not available");
        }
        return parkingSpots.get(0);
    }
}
