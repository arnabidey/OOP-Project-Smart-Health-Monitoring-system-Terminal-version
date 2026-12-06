import java.time.LocalTime;
import java.util.Scanner;
public class Input {

    static Scanner sc = new Scanner(System.in);

    static class Back extends RuntimeException { }

    static String readLine(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    static String getText(String prompt) {
        String s = readLine("[0=Back] " + prompt);
        if (s.equals("0")) {
            throw new Back();
        }
        return s;
    }

    static String getNotEmpty(String prompt) {
        while (true) {
            String s = getText(prompt);
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("This cannot be empty.");
        }
    }

    static int getChoice(int max) {
        while (true) {
            String s = readLine("Choose (0-" + max + "): ");
            if (s.matches("[0-" + max + "]")) {
                return Integer.parseInt(s);
            }
            System.out.println("Wrong choice, try again.");
        }
    }

    static double getNumber(String prompt, double min, double max) {
        while (true) {
            String s = getText(prompt);
            try {
                double n = Double.parseDouble(s);
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException e) { 
            }
            System.out.println("Enter a number between " + min + " and " + max + ".");
        }
    }

    static int getInt(String prompt, int min, int max) {
        return (int) getNumber(prompt, min, max);
    }

static String getUsername(String prompt) {
        while (true) {
            String s = getText(prompt);
            String error = Main.auth.checkUsername(s);
            if (error == null) {
                return s;
            }
            System.out.println(error);
        }
    }

    static String getPassword(String prompt) {
        while (true) {
            String s = getText(prompt);
            String error = AuthService.checkPassword(s);
            if (error == null) {
                return s;
            }
            System.out.println(error);
        }
    }

    static String getName(String prompt) {
        while (true) {
            String s = getText(prompt);
            String error = AuthService.checkName(s);
            if (error == null) {
                return s;
            }
            System.out.println(error);
        }
    }

    static String getEmail(String prompt) {
        while (true) {
            String s = getText(prompt);
            String error = AuthService.checkEmail(s);
            if (error == null) {
                return s;
            }
            System.out.println(error);
        }
    }

    static String getPhone(String prompt) {
        while (true) {
            String s = getText(prompt);
            String error = AuthService.checkPhone(s);
            if (error == null) {
                return s;
            }
            System.out.println(error);
        }
    }

    static String getBloodGroup() {
        while (true) {
            String s = getText("Blood group (A+, A-, B+, B-, AB+, AB-, O+, O-): ").toUpperCase();
            if (s.matches("(A|B|AB|O)[+-]")) {
                return s;
            }
            System.out.println("Invalid blood group.");
        }
    }

    static LocalTime getTime(String prompt) {
        while (true) {
            String s = getText(prompt);
            try {
                return LocalTime.parse(s);
            } catch (Exception e) {
                System.out.println("Use HH:mm, for example 08:30.");
            }
        }
    }

    static void waitForEnter() {
        readLine("\nPress Enter to go back...");
    }
}
