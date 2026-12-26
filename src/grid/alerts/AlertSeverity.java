package grid.alerts;

//  Module: grid.alerts (Owner: Satyam)
//  Defines severity levels for grid telemetry and anomaly alerts.

public enum AlertSeverity {
    INFO(1, "Normal Operation"),
    WARNING(2, "Threshold Approaching"),
    CRITICAL(3, "Immediate Action Required");

    private final int priorityCode;
    private final String description;

    // Enum constructor (implicitly private)
    AlertSeverity(int priorityCode, String description) {
        this.priorityCode = priorityCode;
        this.description = description;
    }

    public int getPriorityCode() {
        return priorityCode;
    }

    public String getDescription() {
        return description;
    }

    // Static utility method to evaluate severity based on percentage of max
    // threshold
    public static AlertSeverity classifyLoad(double current, double maxThreshold) {
        double ratio = current / maxThreshold;
        if (ratio >= 1.0) {
            return CRITICAL;
        } else if (ratio >= 0.85) {
            return WARNING;
        }
        return INFO;
    }

    @Override
    public String toString() {
        return name() + " [Code " + priorityCode + ": " + description + "]";
    }
}