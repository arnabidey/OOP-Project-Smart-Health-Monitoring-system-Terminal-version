import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VitalService {
    private final DataStore db;
    private final AlertService alerts;
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd-MMM-yy HH:mm", Locale.ENGLISH);

    public VitalService(DataStore db, AlertService alerts) {
        this.db = db;
        this.alerts = alerts;
    }

    public VitalRecord record(User u, int sys, int dia, int hr, double temp, int spo2, int sugar) {
        VitalRecord v = new VitalRecord();
        v.id = db.newId();
        v.userId = u.id;
        v.time = LocalDateTime.now();
        v.systolic = sys; v.diastolic = dia; v.heartRate = hr;
        v.temperature = temp; v.spo2 = spo2; v.sugar = sugar;

        HealthEvaluator.Result r = HealthEvaluator.evaluate(v);
        v.status = r.status;
        v.issues = String.join("; ", r.issues);
        db.vitals.add(v);
        StorageService.save(db);

        if (!r.status.equals("NORMAL")) alerts.raise(u, r.status, v.issues);
        return v;
    }

    public List<VitalRecord> history(int userId) {
        List<VitalRecord> list = new ArrayList<>();
        for (VitalRecord v : db.vitals) if (v.userId == userId) list.add(v);
        return list;
    }

    public void printHistory(int userId) {
        List<VitalRecord> list = history(userId);
        if (list.isEmpty()) { System.out.println("No records yet."); return; }
        System.out.printf(Locale.ROOT, "%-16s %-8s %-4s %-6s %-4s %-6s %s%n",
                "Date", "BP", "HR", "Temp", "SpO2", "Sugar", "Status");
        for (VitalRecord v : list)
            System.out.printf(Locale.ROOT, "%-16s %-8s %-4d %-6.1f %-4d %-6d %s%n",
                    v.time.format(F), v.systolic + "/" + v.diastolic, v.heartRate,
                    v.temperature, v.spo2, v.sugar, v.status);
    }

    public void printProgress(int userId) {
        List<VitalRecord> list = history(userId);
        if (list.size() < 2) { System.out.println("Need at least 2 records to show progress."); return; }
        VitalRecord a = list.get(0), b = list.get(list.size() - 1);
        System.out.println("Progress (first -> latest reading):");
        System.out.println(trend("Systolic BP", a.systolic, b.systolic));
        System.out.println(trend("Diastolic BP", a.diastolic, b.diastolic));
        System.out.println(trend("Heart rate", a.heartRate, b.heartRate));
        System.out.println(trend("Temperature", a.temperature, b.temperature));
        System.out.println(trend("SpO2", a.spo2, b.spo2));
        System.out.println(trend("Blood sugar", a.sugar, b.sugar));
        System.out.println("Status: " + a.status + " -> " + b.status);
    }

    private String trend(String name, double from, double to) {
        String arrow = to > from ? "UP  " : (to < from ? "DOWN" : "SAME");
        return String.format(Locale.ROOT, "  %-13s %.1f -> %.1f  [%s]", name, from, to, arrow);
    }
}
