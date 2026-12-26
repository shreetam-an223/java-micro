package grid.app;

import grid.alerts.AlertSeverity;
import grid.monitor.GridMonitorHub;
import grid.monitor.SubStation;
import grid.sensors.Sensor;
import grid.sensors.TemperatureSensor;
import grid.sensors.VoltageSensor;
import java.util.ArrayList;
import java.util.List;

// Entry point: Grid hierarchy banata hai, threads launch karta hai, aur saare test cases demonstrate karta hai
public class Main {
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("   SMART ENERGY GRID MONITORING & ALERT SYSTEM (v1.0)       ");
        System.out.println("============================================================\n");

        GridMonitorHub centralHub = new GridMonitorHub("Bengaluru Central Load Dispatch");

        // 1. Hierarchical SubStation tree setup (Parent -> Zone -> Local)
        SubStation mainGrid = new SubStation("ST-01", "Main 400kV Transmission Hub");
        SubStation northZone = new SubStation("ST-02", "North Zone 110kV Sub-Station");
        SubStation southZone = new SubStation("ST-03", "South Zone 110kV Sub-Station");
        SubStation localFeeder = new SubStation("ST-04", "Indiranagar 11kV Local Feeder");

        mainGrid.addChildStation(northZone);
        mainGrid.addChildStation(southZone);
        northZone.addChildStation(localFeeder);

        // 2. Sensors with test-case readings:
        // - V-101: Normal operation
        // - T-201: Approaching threshold (WARNING) followed by Thermal Overload
        // (PowerOverloadException)
        // - V-301: Normal reading followed by negative corrupted data
        // (SensorMalfunctionException)
        // - T-401: Normal local transformer readings
        Sensor vMain = new VoltageSensor("V-101", "ST-01", 280.0, new double[] { 228.5, 231.0, 235.4 });
        Sensor tNorth = new TemperatureSensor("T-201", "ST-02", 85.0, new double[] { 68.0, 76.5, 91.2 });
        Sensor vSouth = new VoltageSensor("V-301", "ST-03", 280.0, new double[] { 225.0, -15.0, 230.0 });
        Sensor tLocal = new TemperatureSensor("T-401", "ST-04", 85.0, new double[] { 54.0, 58.2, 61.0 });

        mainGrid.addSensor(vMain);
        northZone.addSensor(tNorth);
        southZone.addSensor(vSouth);
        localFeeder.addSensor(tLocal);

        List<Sensor> allSensors = List.of(vMain, tNorth, vSouth, tLocal);
        List<Thread> sensorThreads = new ArrayList<>();

        // 3. Attach hub and start concurrent sensor threads
        System.out.println(">>> Starting Concurrent Sensor Telemetry Threads...\n");
        for (Sensor s : allSensors) {
            s.attachHub(centralHub);
            Thread t = new Thread(s, "Thread-" + s.getSensorId());
            sensorThreads.add(t);
            t.start();
        }

        // 4. Wait for all sensor threads to finish using isAlive() and join()
        for (Thread t : sensorThreads) {
            try {
                if (t.isAlive()) {
                    t.join();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Main thread interrupted while waiting for " + t.getName());
            } finally {
                // finally block demonstrates guaranteed cleanup/verification per thread
            }
        }

        // 5. Run Recursive Cascading Threshold Audit across the entire SubStation tree
        System.out.println("\n============================================================");
        System.out.println("   RECURSIVE CASCADING SUBSTATION AUDIT                     ");
        System.out.println("============================================================");
        StringBuilder cascadeReport = new StringBuilder();
        AlertSeverity gridOverallStatus = mainGrid.auditCascadingThresholds(0, cascadeReport);
        System.out.println(cascadeReport);
        System.out.println("OVERALL GRID STATUS: " + gridOverallStatus);

        // 6. Print Generic GridDataLog summaries
        System.out.println("\n============================================================");
        System.out.println("   CENTRAL HUB AUDIT SUMMARY                                ");
        System.out.println("============================================================");
        System.out.println(centralHub.getTelemetryHistory().formatReport());
        System.out.println();
        System.out.println(centralHub.getCriticalAlerts().formatReport());
    }
}