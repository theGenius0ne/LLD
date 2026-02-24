package services;

import entity.Ticket;
import dto.Vehicle;
import strategy.PricingStrategy;

import java.util.Map;


public class ParkingLot {
    private final ParkingSpotManager parkingSpotManager;
    private final Map<String, Ticket> ticketMap;
    private final PricingStrategy pricingStrategy;

    public ParkingLot(ParkingSpotManager parkingSpotManager, Map<String, Ticket> ticketMap, PricingStrategy pricingStrategy){
        this.parkingSpotManager = parkingSpotManager;
        this.ticketMap = ticketMap;
        this.pricingStrategy = pricingStrategy;
    }

    public Ticket handleEntry(Vehicle vehicle) throws  Exception {
        try {
            if (vehicle == null) {
                throw new Exception("Vehicle should be present");
            }
            String parkingSpotId = this.parkingSpotManager.allocateParking();
            if (parkingSpotId == null) {
                throw new Exception("No parking spot available");
            }
            Ticket ticket = new Ticket(parkingSpotId, vehicle.getVehicleNumber());
            this.ticketMap.put(ticket.getTicketId(), ticket);
            return ticket;
        } catch (Exception e) {
            System.out.println("Encountered error while handling entry " + e.getMessage());
            return null;
        }
    }

    public Boolean handleExit(String ticketId) throws Exception {
        try {
            // validate ticket
            if (ticketId == null || !this.ticketMap.containsKey(ticketId)) {
                throw new Exception("Invalid Ticket Id");
            }
            Ticket ticket = this.ticketMap.get(ticketId);
            String spotId = ticket.getSpotId();
            Double parkingFee = this.pricingStrategy.calculateFee();
            // make payment for parking fee
            System.out.println("Vehicle: " + ticket.getVehicleNumber() + " | Parking Fee: $" + parkingFee);
            this.parkingSpotManager.deallocateParking(spotId);
            this.ticketMap.remove(ticketId);
            return Boolean.TRUE;
        } catch (Exception e) {
            System.out.println("Encountered error while handling exit " + e.getMessage());
            return Boolean.FALSE;
        }
    }
}
