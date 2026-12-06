public class RegisterScreen {

    public void show() {
        System.out.println("\n--- REGISTER ---");

        String username = Input.getUsername("Username (4-20 chars, letters/digits/_): ");
        String password = Input.getPassword("Password (min 6 chars, 1 letter + 1 digit): ");
        String name = Input.getName("Full name: ");
        String email = Input.getEmail("Email: ");
        String phone = Input.getPhone("Your phone (11 digits): ");
        String emName = Input.getName("Emergency contact name: ");
        String emPhone = Input.getPhone("Emergency contact phone (11 digits): ");

        String error = Main.auth.register(username, password, name, email, phone, emName, emPhone);
        if (error != null) {
            System.out.println("Error: " + error);
        } else {
            System.out.println("Registered successfully! Now please login.");
        }
    }
}
