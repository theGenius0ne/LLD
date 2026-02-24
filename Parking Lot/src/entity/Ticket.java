package entity;

import java.util.UUID;

public class Ticket {
    private String ticketId;
    private String spotId;
    private long entryTime;
    private String vehicleNumber;

    public Ticket(String spotId, String vehicleNumber) {
        this.ticketId = UUID.randomUUID().toString();
        this.spotId = spotId;
        this.entryTime = System.currentTimeMillis();
        this.vehicleNumber = vehicleNumber;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getSpotId() {
        return spotId;
    }

    public void setSpotId(String spotId) {
        this.spotId = spotId;
    }

    public long getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(long entryTime) {
        this.entryTime = entryTime;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
}
