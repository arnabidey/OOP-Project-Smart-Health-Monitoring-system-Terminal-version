import java.time.LocalTime;

public class Dashboard {

    private User user;

    public Dashboard(User user) {
        this.user = user;
    }

    public void run() {
        Main.meds.printReminders(user.id);

        while (true) {
            try {
                System.out.println("\n--- MENU (" + user.fullName + ") ---");
                System.out.println("1. Health profile (view/update)");
                System.out.println("2. Record vital signs");
                System.out.println("3. Health history & progress");
                System.out.println("4. Add medicine");
                System.out.println("5. View medicines / mark taken / delete");
                System.out.println("6. Check medicine reminders");
                System.out.println("7. View alerts");
                System.out.println("8. Generate health report");
                System.out.println("9. Update emergency contact");
                System.out.println("0. Logout");

                int choice = Input.getChoice(9);

                if (choice == 1) profileMenu();
                else if (choice == 2) recordVitals();
                else if (choice == 3) showHistory();
                else if (choice == 4) addMedicine();
                else if (choice == 5) manageMedicines();
                else if (choice == 6) showReminders();
                else if (choice == 7) showAlerts();
                else if (choice == 8) makeReport();
                else if (choice == 9) updateEmergencyContact();
                else {
                    if (new LogoutScreen().confirm(user)) {
                        return;
                    }
                }
            } catch (Input.Back e) {
                System.out.println("Going back to the menu...");
            }
        }
    }

    private void profileMenu() {
        HealthProfile old = Main.profiles.get(user.id);
        if (old != null) {
            System.out.println("Age " + old.age + " | " + old.gender + " | Blood " + old.bloodGroup
                    + " | " + old.heightCm + " cm | " + old.weightKg + " kg");
            System.out.println("BMI " + String.format("%.1f", old.bmi()) + " (" + old.bmiCategory() + ")");
            System.out.println("Allergies: " + old.allergies + " | Conditions: " + old.conditions);
            String answer = Input.readLine("Update profile? (y = update, anything else = back): ");
            if (!answer.equalsIgnoreCase("y")) {
                return;
            }
        }

        HealthProfile p = new HealthProfile();
        p.userId = user.id;
        p.age = Input.getInt("Age (1-120): ", 1, 120);
        p.gender = Input.getNotEmpty("Gender: ");
        p.bloodGroup = Input.getBloodGroup();
        p.heightCm = Input.getNumber("Height in cm (30-272): ", 30, 272);
        p.weightKg = Input.getNumber("Weight in kg (2-700): ", 2, 700);
        p.allergies = Input.getNotEmpty("Allergies (or write none): ");
        p.conditions = Input.getNotEmpty("Existing conditions (or write none): ");

        Main.profiles.save(p);
        System.out.println("Saved. BMI = " + String.format("%.1f", p.bmi()) + " (" + p.bmiCategory() + ")");
    }

    private void recordVitals() {
        int sys = Input.getInt("Systolic BP (50-300): ", 50, 300);
        int maxDia = Math.min(200, sys - 1);
        int dia = Input.getInt("Diastolic BP (20-" + maxDia + "): ", 20, maxDia);
        int heartRate = Input.getInt("Heart rate in bpm (20-300): ", 20, 300);
        double temp = Input.getNumber("Temperature in C (25-45): ", 25, 45);
        int spo2 = Input.getInt("SpO2 in % (50-100): ", 50, 100);
        int sugar = Input.getInt("Blood sugar in mg/dL (10-1000): ", 10, 1000);

        VitalRecord v = Main.vitals.record(user, sys, dia, heartRate, temp, spo2, sugar);
        System.out.println("\nHealth status: " + v.status);
    }

    private void showHistory() {
        Main.vitals.printHistory(user.id);
        Main.vitals.printProgress(user.id);
        Input.waitForEnter();
    }

    private void addMedicine() {
        String name = Input.getNotEmpty("Medicine name: ");
        String dose = Input.getNotEmpty("Dosage (e.g. 500mg): ");
        LocalTime time = Input.getTime("Time (HH:mm, e.g. 08:30): ");
        int days = Input.getInt("Number of days (1-365): ", 1, 365);

        Main.meds.add(user.id, name, dose, time, days);
        System.out.println("Medicine scheduled.");
    }

    private void manageMedicines() {
        Main.meds.printAll(user.id);
        System.out.println("1. Mark taken");
        System.out.println("2. Delete");
        System.out.println("0. Back");
        int choice = Input.getChoice(2);
        if (choice == 0) {
            return;
        }

        int id = Input.getInt("Medicine ID: ", 1, 100000);
        boolean done;
        if (choice == 1) {
            done = Main.meds.markTaken(user.id, id);
        } else {
            done = Main.meds.delete(user.id, id);
        }

        if (done) {
            System.out.println("Done.");
        } else {
            System.out.println("Medicine not found.");
        }
    }

    private void showReminders() {
        Main.meds.printReminders(user.id);
        Input.waitForEnter();
    }

    private void showAlerts() {
        Main.alerts.printAlerts(user.id);
        Input.waitForEnter();
    }

    private void makeReport() {
        System.out.println(Main.reports.build(user));
        try {
            System.out.println("Report saved to: " + Main.reports.saveToFile(user));
        } catch (Exception e) {
            System.out.println("Could not save report: " + e.getMessage());
        }
        Input.waitForEnter();
    }

    private void updateEmergencyContact() {
        String name = Input.getName("Contact name: ");
        String phone = Input.getPhone("Contact phone (11 digits): ");

        String error = Main.auth.updateEmergencyContact(user, name, phone);
        if (error == null) {
            System.out.println("Updated.");
        } else {
            System.out.println("Error: " + error);
        }
    }
}
