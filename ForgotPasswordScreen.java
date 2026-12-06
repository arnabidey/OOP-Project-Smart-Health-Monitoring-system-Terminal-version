
public class ForgotPasswordScreen {

    public void show() {
        System.out.println("\n--- FORGOT PASSWORD ---");

        String username = Input.getText("Username: ");
        String phone = Input.getText("Registered phone (11 digits): ");

        User user = Main.auth.findForRecovery(username, phone);
        if (user == null) {
            System.out.println("Username and phone do not match.");
            return;
        }

    
        String code = Main.auth.createResetCode(user);
        System.out.println(">> [SIMULATION] SMS to " + phone + ": your reset code is " + code);

        boolean verified = false;
        for (int i = 1; i <= 3; i++) {
            String entered = Input.getText("Enter the 6-digit code: ");
            String error = Main.auth.verifyResetCode(user, entered);
            if (error == null) {
                verified = true;
                break;
            }
            System.out.println("Wrong code: " + error);
        }
        if (!verified) {
            return;
        }

        String newPassword = Input.getPassword("New password (min 6 chars, 1 letter + 1 digit): ");
        while (true) {
            String again = Input.getText("Confirm new password: ");
            if (again.equals(newPassword)) {
                break;
            }
            System.out.println("Passwords do not match.");
        }

        String error = Main.auth.resetPassword(user, newPassword);
        if (error != null) {
            System.out.println("Error: " + error);
        } else {
            System.out.println("Password changed! Please login with the new password.");
        }
    }
}
