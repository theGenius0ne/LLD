package strategy.impl;

import enums.VehicleType;
import strategy.PricingStrategy;

public class HourlyPricingStrategy implements PricingStrategy {
    private long entryTime;
    private long exitTime;
    private static final double HOURLY_RATE = 5.0;

    public HourlyPricingStrategy(long entryTime, long exitTime) {
        this.entryTime = entryTime;
        this.exitTime = exitTime;
    }

    @Override
    public double calculateFee() {
        // calculate on the basis of hourly logic
        long durationMs = exitTime - entryTime;
        long durationHours = (durationMs + 3599999) / 3600000; // Round up to nearest hour
        return durationHours * HOURLY_RATE;
    }
}
