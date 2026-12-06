import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AlertService {
    private final DataStore db;
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm", Locale.ENGLISH);

    public AlertService(DataStore db) { this.db = db; }

    public void raise(User u, String level, String message) {
        Alert a = new Alert();
        a.userId = u.id;
        a.time = LocalDateTime.now();
        a.level = level;
        a.message = message;

        System.out.println("\n!!! " + level + " ALERT for " + u.fullName + " !!!");
        System.out.println(message);

        if (level.equals("CRITICAL")) {

            System.out.println(">> SMS sent to " + u.emergencyName + " (" + u.emergencyPhone + "): "
                    + u.fullName + " has a critical health condition. " + message);
            System.out.println(">> E-mail sent to " + u.email);
            System.out.println(">> Please call emergency services immediately!");
            a.emergencyNotified = true;
        }
        db.alerts.add(a);
        StorageService.save(db);
    }

    public List<Alert> forUser(int userId) {
        List<Alert> list = new ArrayList<>();
        for (Alert a : db.alerts) if (a.userId == userId) list.add(a);
        return list;
    }

    public void printAlerts(int userId) {
        List<Alert> list = forUser(userId);
        if (list.isEmpty()) { System.out.println("No alerts."); return; }
        for (Alert a : list)
            System.out.println("[" + a.time.format(F) + "] " + a.level
                    + (a.emergencyNotified ? " (contact notified)" : "") + " - " + a.message);
    }
}
