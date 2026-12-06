import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class StorageService {
    private static final Path FILE = Paths.get("health_data.dat");
    private static final Path TMP = Paths.get("health_data.dat.tmp");
    private static final Path USERS_TXT = Paths.get("registered_users.txt");

    public static synchronized DataStore load() {
        if (!Files.exists(FILE)) return new DataStore();
        try {
            byte[] plain = CryptoUtil.decrypt(Files.readAllBytes(FILE));
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(plain))) {
                DataStore db = (DataStore) in.readObject();
                if (db.users == null) db.users = new ArrayList<>();
                if (db.profiles == null) db.profiles = new ArrayList<>();
                if (db.vitals == null) db.vitals = new ArrayList<>();
                if (db.medicines == null) db.medicines = new ArrayList<>();
                if (db.alerts == null) db.alerts = new ArrayList<>();
                exportUsers(db);
                return db;
            }
        } catch (Exception e) {
            System.out.println("Could not read data file: " + e.getMessage());

            try {
                String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.ENGLISH));
                Path backup = Paths.get("health_data.dat.corrupt_" + stamp);
                Files.move(FILE, backup, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Old file kept as " + backup + ". Starting with empty data.");
            } catch (Exception ignored) { }
            return new DataStore();
        }
    }

    public static synchronized void save(DataStore db) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
                out.writeObject(db);
            }

            Files.write(TMP, CryptoUtil.encrypt(bos.toByteArray()));
            try {
                Files.move(TMP, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(TMP, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
        exportUsers(db);
    }

    public static synchronized void exportUsers(DataStore db) {
        try {
            String line = "=".repeat(70);
            StringBuilder sb = new StringBuilder();
            sb.append(line).append("\n REGISTERED USERS  (passwords are shown ENCRYPTED - they cannot be read)\n")
              .append(line).append("\n");
            if (db.users.isEmpty()) sb.append("No users registered yet.\n");
            int n = 1;
            for (User u : db.users) {
                sb.append("\nUser #").append(n++).append("\n");
                sb.append("  User ID                : ").append(u.id).append("\n");
                sb.append("  Username               : ").append(u.username).append("\n");
                sb.append("  Password (encrypted)   : ").append(u.passwordHash).append("\n");
                sb.append("  Full name              : ").append(u.fullName).append("\n");
                sb.append("  Email                  : ").append(u.email).append("\n");
                sb.append("  Phone                  : ").append(u.phone == null ? "(not set)" : u.phone).append("\n");
                sb.append("  Emergency contact name : ").append(u.emergencyName).append("\n");
                sb.append("  Emergency contact phone: ").append(u.emergencyPhone).append("\n");
            }
            sb.append("\n").append(line).append("\n");
            Files.writeString(USERS_TXT, sb.toString());
        } catch (Exception e) {
            System.out.println("Could not write registered_users.txt: " + e.getMessage());
        }
    }
}
