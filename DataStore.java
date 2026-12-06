import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    public List<User> users = new ArrayList<>();
    public List<HealthProfile> profiles = new ArrayList<>();
    public List<VitalRecord> vitals = new ArrayList<>();
    public List<Medicine> medicines = new ArrayList<>();
    public List<Alert> alerts = new ArrayList<>();
    public int nextId = 1;

    public int newId() { return nextId++; }
}
