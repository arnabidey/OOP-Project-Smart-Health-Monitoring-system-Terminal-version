import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ReportService {
    private final ProfileService profiles;
    private final VitalService vitals;
    private final AlertService alerts;
    private final MedicineService meds;
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm", Locale.ENGLISH);

    public ReportService(DataStore db, ProfileService p, VitalService v, AlertService a, MedicineService m) {
        this.profiles = p; this.vitals = v; this.alerts = a; this.meds = m;
    }

    public String build(User u) {
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(60);
        sb.append(line).append("\n  SMART HEALTH MONITORING SYSTEM - HEALTH REPORT\n").append(line).append("\n");
        sb.append("Generated : ").append(LocalDateTime.now().format(F)).append("\n");
        sb.append("Patient   : ").append(u.fullName).append(" (").append(u.username).append(")\n");
        sb.append("Emergency : ").append(u.emergencyName).append(" - ").append(u.emergencyPhone).append("\n\n");

        sb.append("--- PROFILE ---\n");
        HealthProfile p = profiles.get(u.id);
        if (p == null) sb.append("Profile not created.\n");
        else {
            sb.append(String.format(Locale.ROOT, "Age: %d | Gender: %s | Blood group: %s%n", p.age, p.gender, p.bloodGroup));
            sb.append(String.format(Locale.ROOT, "Height: %.1f cm | Weight: %.1f kg | BMI: %.1f (%s)%n",
                    p.heightCm, p.weightKg, p.bmi(), p.bmiCategory()));
            sb.append("Allergies: ").append(p.allergies).append("\nConditions: ").append(p.conditions).append("\n");
        }

        sb.append("\n--- VITAL SIGNS SUMMARY ---\n");
        List<VitalRecord> list = vitals.history(u.id);
        if (list.isEmpty()) sb.append("No vital records.\n");
        else {
            int n = list.size(), normal = 0, warn = 0, crit = 0;
            double sSys = 0, sDia = 0, sHr = 0, sTemp = 0, sSp = 0, sSug = 0;
            for (VitalRecord v : list) {
                sSys += v.systolic; sDia += v.diastolic; sHr += v.heartRate;
                sTemp += v.temperature; sSp += v.spo2; sSug += v.sugar;
                if (v.status.equals("NORMAL")) normal++;
                else if (v.status.equals("WARNING")) warn++;
                else crit++;
            }
            sb.append("Total readings: ").append(n).append(" (Normal ").append(normal)
              .append(", Warning ").append(warn).append(", Critical ").append(crit).append(")\n");
            sb.append(String.format(Locale.ROOT, "Average BP: %.0f/%.0f | HR: %.0f | Temp: %.1f | SpO2: %.0f | Sugar: %.0f%n",
                    sSys / n, sDia / n, sHr / n, sTemp / n, sSp / n, sSug / n));
            VitalRecord last = list.get(n - 1);
            sb.append("Latest (").append(last.time.format(F)).append("): BP ").append(last.systolic).append("/")
              .append(last.diastolic).append(", HR ").append(last.heartRate).append(", Temp ")
              .append(last.temperature).append(", SpO2 ").append(last.spo2).append(", Sugar ")
              .append(last.sugar).append(" -> ").append(last.status).append("\n");
            if (!last.issues.isEmpty()) sb.append("Latest issues: ").append(last.issues).append("\n");
            sb.append("\nOverall assessment: ").append(assessment(warn, crit, n)).append("\n");
        }

        sb.append("\n--- ALERTS ---\n");
        List<Alert> al = alerts.forUser(u.id);
        if (al.isEmpty()) sb.append("No alerts.\n");
        for (Alert a : al)
            sb.append("[").append(a.time.format(F)).append("] ").append(a.level).append(" - ").append(a.message).append("\n");

        sb.append("\n--- MEDICINES ---\n");
        List<Medicine> ml = meds.list(u.id);
        if (ml.isEmpty()) sb.append("No medicines.\n");
        for (Medicine m : ml)
            sb.append(String.format(Locale.ROOT, "%s (%s) at %s for %d days - %s%n", m.name, m.dosage, m.time, m.days,
                    m.isActive() ? "active" : "finished"));

        sb.append("\nNote: This report is informational and not a medical diagnosis.\n").append(line).append("\n");
        return sb.toString();
    }

    private String assessment(int warn, int crit, int n) {
        if (crit > 0 && crit * 4 >= n) return "HIGH RISK - frequent critical readings. Consult a doctor soon.";
        if (crit > 0) return "ATTENTION - some critical readings occurred. Please consult a doctor.";
        if (warn * 2 >= n) return "MODERATE RISK - many warning readings. Monitor closely.";
        return "GOOD - most readings are within normal range.";
    }

    public Path saveToFile(User u) throws Exception {
        Path dir = Paths.get("reports");
        Files.createDirectories(dir);
        Path file = dir.resolve("report_" + u.username.replaceAll("[^A-Za-z0-9_-]", "_") + "_" + LocalDate.now() + ".txt");
        Files.writeString(file, build(u));
        return file;
    }
}
