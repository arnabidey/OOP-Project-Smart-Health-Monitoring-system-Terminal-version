public class LoginScreen {

    public void show() {
        System.out.println("\n--- LOGIN ---");

        while (true) {
            String username = Input.getText("Username: ");
            String password = Input.getText("Password: ");

            User user = Main.auth.login(username, password);
            if (user != null) {
                System.out.println("Welcome, " + user.fullName + "!");
                new Dashboard(user).run();
                return;
            }

            System.out.println("Error: " + Main.auth.lastError);
            System.out.println("1. Try again");
            System.out.println("2. Forgot password");
            System.out.println("0. Back");
            int choice = Input.getChoice(2);

            if (choice == 0) {
                return;
            }
            if (choice == 2) {
                new ForgotPasswordScreen().show();
            }
        }
    }
}
