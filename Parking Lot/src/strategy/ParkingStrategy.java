package strategy;

import entity.ParkingSpot;

import java.util.List;

public interface ParkingStrategy {
    ParkingSpot getSpot(List<ParkingSpot> parkingSpots) throws Exception;
}
