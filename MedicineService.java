import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MedicineService {
    private final DataStore db;

    public MedicineService(DataStore db) { this.db = db; }

    public Medicine add(int userId, String name, String dosage, LocalTime time, int days) {
        Medicine m = new Medicine();
        m.id = db.newId();
        m.userId = userId;
        m.name = name;
        m.dosage = dosage;
        m.time = time;
        m.days = days;
        m.startDate = LocalDate.now();
        db.medicines.add(m);
        StorageService.save(db);
        return m;
    }

    public List<Medicine> list(int userId) {
        List<Medicine> list = new ArrayList<>();
        for (Medicine m : db.medicines) if (m.userId == userId) list.add(m);
        return list;
    }

    public List<Medicine> dueNow(int userId) {
        List<Medicine> due = new ArrayList<>();
        for (Medicine m : list(userId)) if (m.isDue()) due.add(m);
        return due;
    }

    public boolean markTaken(int userId, int medId) {
        for (Medicine m : list(userId))
            if (m.id == medId) {
                m.lastTaken = LocalDate.now();
                StorageService.save(db);
                return true;
            }
        return false;
    }

    public boolean delete(int userId, int medId) {
        boolean removed = db.medicines.removeIf(m -> m.id == medId && m.userId == userId);
        if (removed) StorageService.save(db);
        return removed;
    }

    public void printAll(int userId) {
        List<Medicine> list = list(userId);
        if (list.isEmpty()) { System.out.println("No medicines added."); return; }
        for (Medicine m : list)
            System.out.printf(Locale.ROOT, "ID %-4d %-15s %-10s at %s for %d days  [%s]%n", m.id, m.name, m.dosage,
                    m.time, m.days, !m.isActive() ? "Finished/Inactive"
                            : LocalDate.now().equals(m.lastTaken) ? "Taken today" : "Pending today");
    }

    public void printReminders(int userId) {
        List<Medicine> due = dueNow(userId);
        if (due.isEmpty()) { System.out.println("No pending medicine reminders."); return; }
        System.out.println("*** MEDICINE REMINDER ***");
        for (Medicine m : due)
            System.out.println("  Take " + m.name + " (" + m.dosage + ") - scheduled " + m.time
                    + "  [ID " + m.id + "]");
    }
}
