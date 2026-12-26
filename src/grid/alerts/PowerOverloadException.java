package grid.alerts;

//  Module: grid.alerts (Owner: Satyam)
//  Custom checked exception thrown when telemetry exceeds safe grid thresholds.

public class PowerOverloadException extends Exception {
    private final String stationId;
    private final double recordedValue;
    private final double safeLimit;

    public PowerOverloadException(String stationId, double recordedValue, double safeLimit, String message) {
        super(String.format("OVERLOAD at Station [%s]: %s (Recorded: %.2f, Limit: %.2f)",
                stationId, message, recordedValue, safeLimit));
        this.stationId = stationId;
        this.recordedValue = recordedValue;
        this.safeLimit = safeLimit;
    }

    public String getStationId() {
        return stationId;
    }

    public double getRecordedValue() {
        return recordedValue;
    }

    public double getSafeLimit() {
        return safeLimit;
    }
}