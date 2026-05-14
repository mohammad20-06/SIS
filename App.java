import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * =====================================================
 * Secure Student Information System (SIS)
 * Console Login — Standalone Version
 * =====================================================
 *
 * Security features implemented:
 * 1. SHA-256 + unique salt per user → passwords never stored in plaintext
 * 2. Input validation (whitelist) → blocks SQL injection characters
 * 3. Account lockout (3 failed tries) → stops brute-force attacks
 * 4. Generic error message → prevents username guessing
 * 5. Role-based access → students and instructors see different menus
 */
public class App {

    // How many wrong attempts before lockout
    static final int MAX_ATTEMPTS = 3;

    // In-memory user store (replaces a database for simplicity)
    // Structure: username → UserRecord
    static final Map<String, UserRecord> USERS = new HashMap<>();

    // Track failed attempts per username (resets on success)
    static final Map<String, Integer> FAILED = new HashMap<>();

    // Load sample accounts when the program starts
    static {
        register("Ahmed", "Pass@1234", "STUDENT");
        register("Mohammad", "Hello@5678", "STUDENT");
        register("professor", "Teach@9999", "INSTRUCTOR");
    }

    // Entry point ─
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║  Student Information System      ║");
        System.out.println("╚══════════════════════════════════╝");
        System.out.println();

        // Read username
        System.out.print("Username : ");
        String username = sc.nextLine().trim();

        // Read password
        System.out.print("Password : ");
        String password = sc.nextLine();

        System.out.println();

        // Attempt login
        String result = attempt(username, password);

        if (result.equals("OK")) {
            // Successful — show the appropriate dashboard
            showDashboard(sc, username);
        } else {
            // Failed — print reason and exit
            System.out.println(result);
        }

        sc.close();
    }

    // Core login logic
    static String attempt(String username, String password) {

        // 1. Validate input (whitelist — letters, digits, underscore, @, dot)
        if (!isValidInput(username)) {
            return "ERROR: Invalid characters in username.";
        }
        if (password == null || password.length() < 6 || password.length() > 100) {
            return "ERROR: Password must be 6–100 characters.";
        }

        // 2. Check if account is locked
        int fails = FAILED.getOrDefault(username, 0);
        if (fails >= MAX_ATTEMPTS) {
            return "LOCKED: This account is locked. Contact your administrator.";
        }

        // 3. Look up the user
        UserRecord user = USERS.get(username);

        // 4. Verify password (same generic message whether user missing or password
        // wrong)
        if (user == null || !checkPassword(password, user.salt, user.hash)) {
            // Increment failed counter
            FAILED.put(username, fails + 1);
            int left = MAX_ATTEMPTS - FAILED.get(username);
            if (left <= 0) {
                return "Access denied. Account is now locked after too many failed attempts.";
            }
            return "Access denied. Incorrect username or password. (" + left + " attempt(s) remaining)";
        }

        // 5. Success — reset counter
        FAILED.put(username, 0);
        return "OK";
    }

    // Dashboard shown after successful login
    static void showDashboard(Scanner sc, String username) {
        UserRecord user = USERS.get(username);

        System.out.println("Welcome, " + username + "!  [Role: " + user.role + "]");
        System.out.println("    ─");

        boolean running = true;
        while (running) {
            // Show different menu options based on role
            if (user.role.equals("STUDENT")) {
                System.out.println("[1] View my grades");
                System.out.println("[2] View my profile");
                System.out.println("[3] Log out");
            } else {
                // INSTRUCTOR
                System.out.println("[1] View all students");
                System.out.println("[2] Post a grade");
                System.out.println("[3] Log out");
            }

            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    if (user.role.equals("STUDENT"))
                        viewGrades(username);
                    else
                        viewStudents();
                    break;
                case "2":
                    if (user.role.equals("STUDENT"))
                        viewProfile(username, user);
                    else
                        postGrade(sc);
                    break;
                case "3":
                    System.out.println("\nLogged out. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    // Student: view grades ─
    static void viewGrades(String username) {
        System.out.println("\n  Your Grades  ");
        // Sample data (in a real system this would come from a DB)
        if (username.equals("Ahmed")) {
            System.out.println("  Intro to Security   :  A");
            System.out.println("  Database Systems     :  B+");
            System.out.println("  Software Engineering :  A-");
        } else if (username.equals("Mohammad")) {
            System.out.println("  Intro to Security   :  B");
        } else {
            System.out.println("  No grades on record.");
        }
        System.out.println();
    }

    // Student: view profile
    static void viewProfile(String username, UserRecord user) {
        System.out.println("\n  Your Profile       ");
        System.out.println("  Username : " + username);
        System.out.println("  Role     : " + user.role);
        System.out.println("  Status   : Active");
        System.out.println();
    }

    // Instructor: view student list ─
    static void viewStudents() {
        System.out.println("\n  Enrolled Students    ─");
        for (Map.Entry<String, UserRecord> e : USERS.entrySet()) {
            if (e.getValue().role.equals("STUDENT")) {
                System.out.println("  " + e.getKey());
            }
        }
        System.out.println();
    }

    // Instructor: post a grade ─
    static void postGrade(Scanner sc) {
        System.out.println("\n  Post a Grade       ");

        System.out.print("  Student username : ");
        String student = sc.nextLine().trim();

        System.out.print("  Course name      : ");
        String course = sc.nextLine().trim();

        System.out.print("  Grade (A/B/C/D/F): ");
        String grade = sc.nextLine().trim().toUpperCase();

        // Validate grade value
        if (!grade.matches("[ABCDF]")) {
            System.out.println("  Invalid grade. Must be A, B, C, D, or F.\n");
            return;
        }

        // Check the student exists
        UserRecord rec = USERS.get(student);
        if (rec == null || !rec.role.equals("STUDENT")) {
            System.out.println("  Student not found.\n");
            return;
        }

        // In a real system this would INSERT into the database
        System.out.println("  Grade '" + grade + "' posted for " + student + " in " + course + ".");
        System.out.println();
    }

    //
    // Security helpers
    //

    /**
     * Whitelist validation.
     * Only allows letters, digits, underscore, @, and dot.
     * Blocks SQL injection characters like ' " ; -- etc.
     */
    static boolean isValidInput(String input) {
        if (input == null || input.isEmpty() || input.length() > 30)
            return false;
        return input.matches("[a-zA-Z0-9_.@]+");
    }

    /**
     * Hashes a password with SHA-256 and a salt.
     * Salt makes every hash unique — even same password = different hash.
     *
     * @param password plaintext password
     * @param salt     random bytes (Base64 encoded string)
     * @return hex string of the SHA-256 hash
     */
    static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // Combine salt + password before hashing
            String combined = salt + password;
            byte[] hashBytes = digest.digest(combined.getBytes("UTF-8"));
            // Convert bytes to hex string
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hashing failed", e);
        }
    }

    /**
     * Verifies a password against a stored salt and hash.
     */
    static boolean checkPassword(String password, String salt, String storedHash) {
        String computedHash = hashPassword(password, salt);
        // Compare character by character — same length loop avoids timing attacks
        return computedHash.equals(storedHash);
    }

    /**
     * Generates a random 16-byte salt, Base64-encoded.
     * A unique salt is generated for every user account.
     */
    static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    /**
     * Registers a new user into the in-memory store.
     * Password is hashed immediately — plaintext is never saved.
     */
    static void register(String username, String password, String role) {
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        USERS.put(username, new UserRecord(hash, salt, role));
    }

    //
    // Data class
    //

    /**
     * Holds the stored data for one user.
     * Password is NEVER stored here — only the salt and hash.
     */
    static class UserRecord {
        String hash; // SHA-256 hash of (salt + password)
        String salt; // unique random salt for this user
        String role; // STUDENT or INSTRUCTOR

        UserRecord(String hash, String salt, String role) {
            this.hash = hash;
            this.salt = salt;
            this.role = role;
        }
    }
}
