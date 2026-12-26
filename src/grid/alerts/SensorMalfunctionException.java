package grid.alerts;

public class SensorMalfunctionException extends Exception {
    private final String sensorId;

    public SensorMalfunctionException(String sensorId, String message) {
        super("Sensor [" + sensorId + "] Malfunction: " + message);
        this.sensorId = sensorId;
    }

    // Overloaded constructor supporting exception chaining
    public SensorMalfunctionException(String sensorId, String message, Throwable cause) {
        super("Sensor [" + sensorId + "] Malfunction: " + message, cause);
        this.sensorId = sensorId;
    }

    public String getSensorId() {
        return sensorId;
    }
}