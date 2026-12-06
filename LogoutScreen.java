public class LogoutScreen {

    public boolean confirm(User user) {
        String answer = Input.readLine("Logout? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            System.out.println("Logged out. Goodbye, " + user.fullName + "!");
            return true;
        }
        return false;
    }

    public void exitProgram() {
        System.out.println("Logged out. Stay healthy! Goodbye.");
    }
}
