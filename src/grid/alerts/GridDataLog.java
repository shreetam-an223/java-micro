package grid.alerts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Generic class <T>: kisi bhi data type (String alerts, Double readings, etc.) ko store karne ke liye
public class GridDataLog<T> {
    private final String logCategory;
    private final List<T> entries;

    public GridDataLog(String logCategory) {
        this.logCategory = logCategory;
        this.entries = new ArrayList<>();
    }

    // synchronized: taaki jab multiple sensor threads ek saath log add karein toh
    // data corrupt na ho
    public synchronized void addEntry(T entry) {
        if (entry != null) {
            entries.add(entry);
        }
    }

    public synchronized List<T> getAllEntries() {
        // Unmodifiable list return kar rahe hain taaki bahar se koi directly list
        // modify na kar sake (encapsulation)
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }

    public synchronized int getTotalCount() {
        return entries.size();
    }

    public String getLogCategory() {
        return logCategory;
    }

    // String.join use karke saare entries ko ek clean formatted report mein convert
    // kar rahe hain
    public synchronized String formatReport() {
        List<String> stringified = new ArrayList<>();
        for (T item : entries) {
            stringified.add("  -> " + item.toString());
        }
        return "=== " + logCategory + " (" + entries.size() + " records) ===\n"
                + String.join("\n", stringified);
    }
}