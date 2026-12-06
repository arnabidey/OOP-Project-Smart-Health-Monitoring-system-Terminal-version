public class Main {

    static DataStore db = StorageService.load();
    static AuthService auth = new AuthService(db);
    static ProfileService profiles = new ProfileService(db);
    static AlertService alerts = new AlertService(db);
    static VitalService vitals = new VitalService(db, alerts);
    static MedicineService meds = new MedicineService(db);
    static ReportService reports = new ReportService(db, profiles, vitals, alerts, meds);

    public static void main(String[] args) {
        System.out.println("=== SMART HEALTH MONITORING SYSTEM ===");

        while (true) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Forgot password");
            System.out.println("0. Logout");
            int choice = Input.getChoice(3);

            try {
                if (choice == 1) {
                    new RegisterScreen().show();
                } else if (choice == 2) {
                    new LoginScreen().show();
                } else if (choice == 3) {
                    new ForgotPasswordScreen().show();
                } else {
                    new LogoutScreen().exitProgram();
                    break;
                }
            } catch (Input.Back e) {
                System.out.println("Going back to the main menu...");
            }
        }
    }
}
