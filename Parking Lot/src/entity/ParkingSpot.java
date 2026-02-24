package entity;

import enums.SpotType;

import java.util.UUID;

public class ParkingSpot {
    private String spotId;
    private SpotType spotType;
    private Boolean isOccupied;

    public ParkingSpot(SpotType spotType) {
        this.spotId = UUID.randomUUID().toString();
        this.spotType = spotType;
    }

    public String getSpotId() {
        return spotId;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public Boolean getIsOccupied(){
        return this.isOccupied;
    }

    public void setIsOccupied(Boolean isOccupied){
        this.isOccupied = isOccupied;
    }
}
