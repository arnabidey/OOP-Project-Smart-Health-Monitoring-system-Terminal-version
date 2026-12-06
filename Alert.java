import java.io.Serializable;
import java.time.LocalDateTime;

public class Alert implements Serializable {
    private static final long serialVersionUID = 1L;
    public int userId;
    public LocalDateTime time;
    public String level, message;
    public boolean emergencyNotified;
}
