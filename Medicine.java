import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Medicine implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id, userId, days;
    public String name, dosage;
    public LocalTime time;
    public LocalDate startDate, lastTaken;

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && !today.isAfter(startDate.plusDays(days - 1L));
    }

    public boolean isDue() {
        return isActive() && !LocalDate.now().equals(lastTaken) && !LocalTime.now().isBefore(time);
    }
}
