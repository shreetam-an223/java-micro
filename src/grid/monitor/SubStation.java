package grid.monitor;

import grid.alerts.AlertSeverity;
import grid.alerts.PowerOverloadException;
import grid.alerts.SensorMalfunctionException;
import grid.sensors.Sensor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Tree node structure: har SubStation ke apne sensors aur downstream child SubStations ho sakte hain
public class SubStation {
    private final String stationId;
    private final String zoneName;
    private final List<Sensor> sensors;
    private final List<SubStation> childStations;

    public SubStation(String stationId, String zoneName) {
        this.stationId = stationId;
        this.zoneName = zoneName;
        this.sensors = new ArrayList<>();
        this.childStations = new ArrayList<>();
    }

    public void addSensor(Sensor sensor) {
        if (sensor != null) {
            sensors.add(sensor);
        }
    }

    public void addChildStation(SubStation child) {
        if (child != null) {
            childStations.add(child);
        }
    }

    public String getStationId() {
        return stationId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public List<Sensor> getSensors() {
        return Collections.unmodifiableList(sensors);
    }

    public List<SubStation> getChildStations() {
        return Collections.unmodifiableList(childStations);
    }

    // RECURSIVE METHOD: Parent station se start hokar saare nested child
    // sub-stations ke thresholds check karta hai
    public AlertSeverity auditCascadingThresholds(int depth, StringBuilder reportBuffer) {
        String indent = "  ".repeat(depth);
        AlertSeverity worstSeverity = AlertSeverity.INFO;

        reportBuffer.append(String.format("%s[Station %s - %s]\n", indent, stationId, zoneName));

        // Base step: current station ke saare sensors evaluate karo
        for (Sensor sensor : sensors) {
            try {
                if (!sensor.isOperational()) {
                    reportBuffer
                            .append(String.format("%s  * %s -> OFFLINE (Malfunction)\n", indent, sensor.getSensorId()));
                    worstSeverity = AlertSeverity.CRITICAL;
                    continue;
                }
                AlertSeverity status = sensor.evaluateStatus();
                reportBuffer.append(String.format("%s  * %s: %.2f%s -> %s\n",
                        indent, sensor.getSensorId(), sensor.getCurrentReading(), sensor.getUnit(), status.name()));
                if (status.getPriorityCode() > worstSeverity.getPriorityCode()) {
                    worstSeverity = status;
                }
            } catch (SensorMalfunctionException | PowerOverloadException e) {
                reportBuffer
                        .append(String.format("%s  * %s -> ALERT: %s\n", indent, sensor.getSensorId(), e.getMessage()));
                worstSeverity = AlertSeverity.CRITICAL;
            }
        }

        // Recursive step: har downstream child sub-station ke liye khud ko call karo
        // (depth + 1)
        for (SubStation child : childStations) {
            AlertSeverity childSeverity = child.auditCascadingThresholds(depth + 1, reportBuffer);
            if (childSeverity.getPriorityCode() > worstSeverity.getPriorityCode()) {
                worstSeverity = childSeverity;
            }
        }

        return worstSeverity;
    }
}