package strategy.impl;

import enums.VehicleType;
import strategy.PricingStrategy;

public class FixedPricingStrategy implements PricingStrategy {
    @Override
    public double calculateFee() {
        return 10.0;
    }
}
