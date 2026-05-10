package eu.velo.create_train_additions;

/**
 * Enum for different speed units
 */
public enum SpeedUnit {
    KMH("km/h", 1.0),           // Kilometers per hour
    MPH("mph", 0.621371),        // Miles per hour
    BPS("bps", 1.0 / 3.6);            // Blocks per second

    private final String displayName;
    private final double conversionFactor;

    SpeedUnit(String displayName, double conversionFactor) {
        this.displayName = displayName;
        this.conversionFactor = conversionFactor;
    }

    /**
     * Convert speed from km/h to this unit
     * @param kmh Speed in km/h
     * @return Speed in this unit
     */
    public double convertFromKmh(double kmh) {
        if (this == KMH) {
            return kmh;
        } else if (this == MPH) {
            // 1 km/h = 0.621371 mph
            return kmh * conversionFactor;
        } else if (this == BPS) {
            // 1 km/h = 1/3.6 blocks per second
            return kmh * conversionFactor;
        }
        return kmh;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getConversionFactor() {
        return conversionFactor;
    }
}
