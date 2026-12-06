import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class AuthService {
    private static final long CODE_VALID_MS = 5 * 60 * 1000L;

    private final DataStore db;
    private final Map<String, Integer> failed = new HashMap<>();
    private final Map<Integer, String> resetCodes = new HashMap<>();
    private final Map<Integer, Long> resetExpiry = new HashMap<>();
    private final Set<Integer> verified = new HashSet<>();
    private final SecureRandom rnd = new SecureRandom();
    public String lastError = "";

    public AuthService(DataStore db) { this.db = db; }

    public String checkUsername(String s) {
        if (s == null || !s.matches("[A-Za-z0-9_]{4,20}"))
            return "Username must be 4-20 characters: only letters, digits and underscore (_), no spaces.";
        for (User u : db.users)
            if (u.username.equalsIgnoreCase(s)) return "Username already exists. Choose another one.";
        return null;
    }

    public static String checkPassword(String s) {
        if (s == null || s.length() < 6 || !s.matches(".*[A-Za-z].*") || !s.matches(".*\\d.*"))
            return "Password must be at least 6 characters with at least 1 letter AND 1 digit.";
        return null;
    }

    public static String checkEmail(String s) {
        if (s == null || !s.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$"))
            return "Invalid email address (example: name@example.com).";
        return null;
    }

    public static String checkPhone(String s) {
        if (s == null || !s.matches("\\d{11}"))
            return "Phone number must be exactly 11 digits (example: 01712345678).";
        return null;
    }

    public static String checkName(String s) {
        if (s == null || s.isBlank()) return "This field cannot be empty.";
        return null;
    }

    public String register(String username, String pw, String fullName, String email, String phone,
                           String emName, String emPhone) {
        String e;
        if ((e = checkUsername(username)) != null) return e;
        if ((e = checkPassword(pw)) != null) return e;
        if ((e = checkName(fullName)) != null) return "Full name: " + e;
        if ((e = checkEmail(email)) != null) return e;
        if ((e = checkPhone(phone)) != null) return e;
        if ((e = checkName(emName)) != null) return "Emergency contact name: " + e;
        if ((e = checkPhone(emPhone)) != null) return e;

        User u = new User();
        u.id = db.newId();
        u.username = username;
        u.salt = PasswordUtil.newSalt();
        u.passwordHash = PasswordUtil.hash(pw, u.salt);
        u.fullName = fullName;
        u.email = email;
        u.phone = phone;
        u.emergencyName = emName;
        u.emergencyPhone = emPhone;
        db.users.add(u);
        StorageService.save(db);
        return null;
    }

    public User login(String username, String pw) {
        if (username == null || pw == null) { lastError = "Invalid username or password."; return null; }
        String key = username.toLowerCase();
        if (failed.getOrDefault(key, 0) >= 3) {
            lastError = "Account locked for this session after 3 failed attempts.";
            return null;
        }
        for (User u : db.users) {
            if (u.username.equalsIgnoreCase(username) && sameHash(u.passwordHash, PasswordUtil.hash(pw, u.salt))) {
                failed.remove(key);
                return u;
            }
        }
        failed.merge(key, 1, Integer::sum);
        lastError = "Invalid username or password.";
        return null;
    }

    private static boolean sameHash(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    public String updateEmergencyContact(User u, String name, String phone) {
        String e;
        if ((e = checkName(name)) != null) return "Contact name: " + e;
        if ((e = checkPhone(phone)) != null) return e;
        u.emergencyName = name;
        u.emergencyPhone = phone;
        StorageService.save(db);
        return null;
    }

    public User findForRecovery(String username, String phone) {
        if (username == null || phone == null) return null;
        for (User u : db.users) {
            if (!u.username.equalsIgnoreCase(username)) continue;
            String registered = (u.phone != null && !u.phone.isEmpty()) ? u.phone : u.emergencyPhone;
            if (phone.equals(registered)) return u;
        }
        return null;
    }

    public String createResetCode(User u) {
        String code = String.format(Locale.ROOT, "%06d", rnd.nextInt(1_000_000));
        resetCodes.put(u.id, code);
        resetExpiry.put(u.id, System.currentTimeMillis() + CODE_VALID_MS);
        verified.remove(u.id);
        return code;
    }

    public boolean hasActiveCode(User u) {
        Long exp = resetExpiry.get(u.id);
        if (exp == null || !resetCodes.containsKey(u.id)) return false;
        if (System.currentTimeMillis() > exp) { clearReset(u); return false; }
        return true;
    }

    public String verifyResetCode(User u, String entered) {
        if (!hasActiveCode(u)) return "Code expired. Please start 'Forgot password' again.";
        if (entered == null || !resetCodes.get(u.id).equals(entered.trim())) return "Wrong code.";
        verified.add(u.id);
        return null;
    }

    public String resetPassword(User u, String newPw) {
        if (!verified.contains(u.id)) return "Code not verified.";
        String e = checkPassword(newPw);
        if (e != null) return e;
        u.salt = PasswordUtil.newSalt();
        u.passwordHash = PasswordUtil.hash(newPw, u.salt);
        failed.remove(u.username.toLowerCase());
        clearReset(u);
        StorageService.save(db);
        return null;
    }

    private void clearReset(User u) {
        resetCodes.remove(u.id);
        resetExpiry.remove(u.id);
        verified.remove(u.id);
    }
}
