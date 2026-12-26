package grid.sensors;

import grid.alerts.AlertSeverity;
import grid.alerts.PowerOverloadException;
import grid.alerts.SensorMalfunctionException;

// Concrete subclass 1: Voltage readings aur surge limits handle karta hai
public class VoltageSensor extends Sensor {
    private final double maxSafeVoltage; // e.g., 250.0 Volts

    public VoltageSensor(String sensorId, String stationId, double maxSafeVoltage, double[] simulatedReadings) {
        super(sensorId, stationId, simulatedReadings);
        this.maxSafeVoltage = maxSafeVoltage;
    }

    @Override
    public String getUnit() {
        return "V";
    }

    @Override
    public double getMaxThreshold() {
        return maxSafeVoltage;
    }

    @Override
    public Double readTelemetry() throws SensorMalfunctionException {
        Double reading = getCurrentReading();
        // Agar reading null, NaN, ya negative hai toh hardware malfunction exception
        // throw hoga
        if (reading == null || reading.isNaN() || reading < 0) {
            throw new SensorMalfunctionException(getSensorId(),
                    "Corrupted voltage reading detected: " + reading);
        }
        return reading;
    }

    @Override
    public AlertSeverity evaluateStatus() throws SensorMalfunctionException, PowerOverloadException {
        Double voltage = readTelemetry(); // Unboxing automatically hoti hai comparison ke waqt
        AlertSeverity severity = AlertSeverity.classifyLoad(voltage, maxSafeVoltage);

        if (severity == AlertSeverity.CRITICAL) {
            throw new PowerOverloadException(getStationId(), voltage, maxSafeVoltage,
                    "High voltage surge on sensor " + getSensorId());
        }
        return severity;
    }
}