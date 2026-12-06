import java.util.ArrayList;
import java.util.List;

public class HealthEvaluator {

    public static class Result {
        public String status = "NORMAL";
        public List<String> issues = new ArrayList<>();

        void warn(String m) {
            issues.add("WARNING: " + m);
            if (!status.equals("CRITICAL")) status = "WARNING";
        }

        void crit(String m) {
            issues.add("CRITICAL: " + m);
            status = "CRITICAL";
        }
    }

    public static Result evaluate(VitalRecord v) {
        Result r = new Result();

        if (v.systolic >= 180 || v.diastolic >= 120) r.crit("Hypertensive crisis (BP " + v.systolic + "/" + v.diastolic + ")");
        else if (v.systolic <= 80 || v.diastolic <= 50) r.crit("Very low blood pressure (" + v.systolic + "/" + v.diastolic + ")");
        else if (v.systolic >= 140 || v.diastolic >= 90) r.warn("High blood pressure (" + v.systolic + "/" + v.diastolic + ")");
        else if (v.systolic < 90 || v.diastolic < 60) r.warn("Low blood pressure (" + v.systolic + "/" + v.diastolic + ")");

        if (v.heartRate > 130 || v.heartRate < 40) r.crit("Dangerous heart rate (" + v.heartRate + " bpm)");
        else if (v.heartRate > 100) r.warn("Tachycardia - fast heart rate (" + v.heartRate + " bpm)");
        else if (v.heartRate < 60) r.warn("Bradycardia - slow heart rate (" + v.heartRate + " bpm)");

        if (v.temperature >= 39.5 || v.temperature < 35.0) r.crit("Dangerous body temperature (" + v.temperature + " C)");
        else if (v.temperature >= 37.8) r.warn("Fever (" + v.temperature + " C)");

        if (v.spo2 < 90) r.crit("Very low oxygen level (SpO2 " + v.spo2 + "%)");
        else if (v.spo2 < 95) r.warn("Low oxygen level (SpO2 " + v.spo2 + "%)");

        if (v.sugar >= 300 || v.sugar < 54) r.crit("Dangerous blood sugar (" + v.sugar + " mg/dL)");
        else if (v.sugar >= 180) r.warn("High blood sugar (" + v.sugar + " mg/dL)");
        else if (v.sugar < 70) r.warn("Low blood sugar (" + v.sugar + " mg/dL)");

        return r;
    }
}
