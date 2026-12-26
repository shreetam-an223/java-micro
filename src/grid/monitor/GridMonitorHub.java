package grid.monitor;

import grid.alerts.AlertSeverity;
import grid.alerts.GridDataLog;
import grid.sensors.Sensor;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Central Control Room: saare concurrent sensor threads yahan synchronized tarike se data bhejte hain
public class GridMonitorHub {
    private final String hubName;
    // Thread-safe StringBuffer required by prompt for central event logging
    private final StringBuffer eventLog;
    // Generic GridDataLog<T> instances for typed telemetry & alert records
    private final GridDataLog<String> telemetryHistory;
    private final GridDataLog<String> criticalAlerts;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public GridMonitorHub(String hubName) {
        this.hubName = hubName;
        this.eventLog = new StringBuffer();
        this.telemetryHistory = new GridDataLog<>("Telemetry Stream Log");
        this.criticalAlerts = new GridDataLog<>("Critical Anomalies & Alerts");
    }

    // synchronized method: ek time par sirf ek sensor thread hub mein entry likh
    // sakta hai (prevents race condition)
    public synchronized void receiveTelemetry(Sensor sensor, Double reading, AlertSeverity severity) {
        String timestamp = LocalTime.now().format(TIME_FMT);
        String threadName = Thread.currentThread().getName();
        String entry = String.format("[%s] [%s] [%s] %s -> %.2f%s",
                timestamp, threadName, severity.name(), sensor, reading, sensor.getUnit());

        eventLog.append(entry).append("\n");
        telemetryHistory.addEntry(entry);

        if (severity == AlertSeverity.WARNING || severity == AlertSeverity.CRITICAL) {
            criticalAlerts.addEntry(entry);
        }

        System.out.println(entry);
    }

    // synchronized anomaly handler: jab SensorMalfunctionException ya
    // PowerOverloadException catch hota hai
    public synchronized void reportAnomaly(Sensor sensor, AlertSeverity severity, String errorMessage) {
        String timestamp = LocalTime.now().format(TIME_FMT);
        String threadName = Thread.currentThread().getName();
        String alertEntry = String.format("[%s] [%s] [%s] ALERT from %s | %s",
                timestamp, threadName, severity.name(), sensor.getSensorId(), errorMessage);

        eventLog.append(alertEntry).append("\n");
        criticalAlerts.addEntry(alertEntry);

        System.err.println(alertEntry);
    }

    public String getEventLogSnapshot() {
        return eventLog.toString();
    }

    public GridDataLog<String> getTelemetryHistory() {
        return telemetryHistory;
    }

    public GridDataLog<String> getCriticalAlerts() {
        return criticalAlerts;
    }

    public String getHubName() {
        return hubName;
    }
}