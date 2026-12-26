package grid.sensors;

import grid.alerts.AlertSeverity;
import grid.alerts.PowerOverloadException;
import grid.alerts.SensorMalfunctionException;
import grid.monitor.GridMonitorHub;

// Abstract base class + Runnable: taaki har sensor apna alag thread chala sake
public abstract class Sensor implements Monitorable, Runnable {
    // Private fields for strict data encapsulation
    private final String sensorId;
    private final String stationId;
    private Double currentReading; // Wrapper class Double (autoboxing ke liye)
    private boolean operational;
    private final double[] simulatedReadings;
    private GridMonitorHub hub;

    public Sensor(String sensorId, String stationId, double[] simulatedReadings) {
        this.sensorId = sensorId;
        this.stationId = stationId;
        this.simulatedReadings = simulatedReadings;
        this.operational = true;
    }

    public void attachHub(GridMonitorHub hub) {
        this.hub = hub;
    }

    public String getSensorId() {
        return sensorId;
    }

    public String getStationId() {
        return stationId;
    }

    // Protected setter: sirf subclasses (VoltageSensor, TemperatureSensor) hi
    // reading update kar sakti hain
    protected void setCurrentReading(Double currentReading) {
        this.currentReading = currentReading;
    }

    public Double getCurrentReading() {
        return currentReading;
    }

    protected void setOperational(boolean operational) {
        this.operational = operational;
    }

    @Override
    public boolean isOperational() {
        return operational;
    }

    // Abstract methods: har child sensor apni threshold logic khud likhega
    // (Polymorphism)
    public abstract String getUnit();

    public abstract double getMaxThreshold();

    // Thread execution: jab thread.start() hoga toh yeh loop saari simulated
    // readings hub ko bhejega
    @Override
    public void run() {
        if (hub == null)
            return;
        for (double val : simulatedReadings) {
            try {
                // Autoboxing: primitive double automatically Double wrapper mein convert ho
                // raha hai
                setCurrentReading(val);
                Double verified = readTelemetry();
                AlertSeverity severity = evaluateStatus();
                hub.receiveTelemetry(this, verified, severity);
                Thread.sleep(250); // Real-time telemetry delay simulate karne ke liye
            } catch (SensorMalfunctionException e) {
                setOperational(false);
                hub.reportAnomaly(this, AlertSeverity.CRITICAL, e.getMessage());
                break; // Malfunction hone par sensor thread ruk jayega
            } catch (PowerOverloadException e) {
                hub.reportAnomaly(this, AlertSeverity.CRITICAL, e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    @Override
    public String toString() {
        return String.format("%s [%s @ Station %s]", getClass().getSimpleName(), sensorId, stationId);
    }
}