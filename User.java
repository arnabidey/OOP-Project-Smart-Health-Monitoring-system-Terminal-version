import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public String username, passwordHash, salt, fullName, email;
    public String emergencyName, emergencyPhone;

    public String phone;
}
