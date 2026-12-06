public class ProfileService {
    private final DataStore db;

    public ProfileService(DataStore db) { this.db = db; }

    public HealthProfile get(int userId) {
        for (HealthProfile p : db.profiles) if (p.userId == userId) return p;
        return null;
    }

    public void save(HealthProfile p) {
        db.profiles.removeIf(x -> x.userId == p.userId);
        db.profiles.add(p);
        StorageService.save(db);
    }
}
