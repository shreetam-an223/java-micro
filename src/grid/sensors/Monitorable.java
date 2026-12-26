package grid.sensors;

import grid.alerts.AlertSeverity;
import grid.alerts.PowerOverloadException;
import grid.alerts.SensorMalfunctionException;

// Interface: har sensor ko yeh 3 methods implement karne hi padenge (contract enforce karta hai)
public interface Monitorable {
    Double readTelemetry() throws SensorMalfunctionException;

    AlertSeverity evaluateStatus() throws SensorMalfunctionException, PowerOverloadException;

    boolean isOperational();
}