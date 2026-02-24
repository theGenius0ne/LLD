package services;

import entity.ParkingSpot;
import strategy.ParkingStrategy;

import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingSpotManager {
    private final Map<String, ParkingSpot> parkingSpots;
    private final ParkingStrategy parkingStrategy;
    private final ReentrantLock lock = new ReentrantLock(true);

    public ParkingSpotManager(Map<String, ParkingSpot> parkingSpots, ParkingStrategy parkingStrategy){
        this.parkingSpots = parkingSpots;
        this.parkingStrategy = parkingStrategy;
    }

    public String allocateParking() throws Exception {
        try {
            this.lock.lock();
            ParkingSpot parkingSpot = this.parkingStrategy.getSpot(parkingSpots.values().stream().toList());
            parkingSpot.setIsOccupied(Boolean.TRUE);
            return parkingSpot.getSpotId();
        } catch (Exception e) {
            System.out.println("Encountered error while allocating parking spot " + e.getMessage());
            throw e;
        } finally {
            this.lock.unlock();
        }
    }

    public void deallocateParking(String spotId) throws Exception {
        try {
            this.lock.lock();
            ParkingSpot parkingSpot = this.parkingSpots.get(spotId);
            if (parkingSpot == null) {
                throw new Exception("Incorrect parking spot");
            }
            parkingSpot.setIsOccupied(Boolean.FALSE);
        } catch (Exception e) {
            System.out.println("Encountered error while deallocating parking spot " + e.getMessage());
            throw e;
        } finally {
            this.lock.unlock();
        }
    }
}
