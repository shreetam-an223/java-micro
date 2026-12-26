package grid.sensors;

import grid.alerts.AlertSeverity;
import grid.alerts.PowerOverloadException;
import grid.alerts.SensorMalfunctionException;

// Concrete subclass 2: Transformer temperature aur thermal overload handle karta hai
public class TemperatureSensor extends Sensor {
    private final double maxSafeTempCelsius; // e.g., 85.0 °C

    public TemperatureSensor(String sensorId, String stationId, double maxSafeTempCelsius, double[] simulatedReadings) {
        super(sensorId, stationId, simulatedReadings);
        this.maxSafeTempCelsius = maxSafeTempCelsius;
    }

    @Override
    public String getUnit() {
        return "°C";
    }

    @Override
    public double getMaxThreshold() {
        return maxSafeTempCelsius;
    }

    @Override
    public Double readTelemetry() throws SensorMalfunctionException {
        Double reading = getCurrentReading();
        // Physical bounds check: -50°C se neeche ya NaN reading ka matlab sensor kharab
        // hai
        if (reading == null || reading.isNaN() || reading < -50.0) {
            throw new SensorMalfunctionException(getSensorId(),
                    "Out-of-range thermal reading detected: " + reading);
        }
        return reading;
    }

    @Override
    public AlertSeverity evaluateStatus() throws SensorMalfunctionException, PowerOverloadException {
        Double temp = readTelemetry();
        AlertSeverity severity = AlertSeverity.classifyLoad(temp, maxSafeTempCelsius);

        if (severity == AlertSeverity.CRITICAL) {
            throw new PowerOverloadException(getStationId(), temp, maxSafeTempCelsius,
                    "Transformer thermal overload on sensor " + getSensorId());
        }
        return severity;
    }
}