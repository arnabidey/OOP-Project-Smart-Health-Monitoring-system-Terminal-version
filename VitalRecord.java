import java.io.Serializable;
import java.time.LocalDateTime;

public class VitalRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id, userId;
    public LocalDateTime time;
    public int systolic, diastolic, heartRate, spo2, sugar;
    public double temperature;
    public String status = "NORMAL";
    public String issues = "";
}
