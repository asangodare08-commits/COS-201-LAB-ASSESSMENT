import java.io.IOException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * SCMSApp.java
 * COS201 Mid-Semester Lab Assessment: Student Course Management (Mini-System)
 *
 * Console-based menu driver. Wires together Course and CourseManager and
 * handles all user interaction, input validation, and exception handling.
 *
 * To run:
 *   javac *.java
 *   java SCMSApp
 */
public class SCMSApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final CourseManager manager = new CourseManager();

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println(" STUDENT COURSE MANAGEMENT SYSTEM  -  COS201 Lab");
        System.out.println("=================================================");
        runMenu();
        scanner.close();
        System.out.println("\nGoodbye! Your session has ended.");
    }

    /**
     * Main iterative menu loop. (Recursion for this project is demonstrated
     * inside CourseManager: recursiveSearch() and recursiveCount().)
     */
    private static void runMenu() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readMenuChoice();

            switch (choice) {
                case 1 -> handleAddCourse();
                case 2 -> handleViewAll();
                case 3 -> handleSearch();
                case 4 -> handleTotalUnits();
                case 5 -> handleSave();
                case 6 -> handleLoad();
                case 7 -> running = false;
                default -> System.out.println("Please choose a valid option (1-7).");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n-------------------------------------------------");
        System.out.println("1. Add Course");
        System.out.println("2. View All Courses");
        System.out.println("3. Search Course by Code");
        System.out.println("4. Compute Total Units");
        System.out.println("5. Save to File");
        System.out.println("6. Load from File");
        System.out.println("7. Exit Program");
        System.out.println("-------------------------------------------------");
        System.out.print("Enter your choice (1-7): ");
    }

    /**
     * Reads the menu choice safely -- handles non-numeric input without crashing.
     */
    private static int readMenuChoice() {
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1; // signals "invalid" back to the switch's default branch
        }
    }

    // ---------------------------------------------------------------
    // 1. ADD COURSE
    // ---------------------------------------------------------------
    private static void handleAddCourse() {
        try {
            System.out.print("Enter course code (e.g. COS201): ");
            String code = scanner.nextLine();

            System.out.print("Enter course title (e.g. Programming I): ");
            String title = scanner.nextLine();

            System.out.print("Enter course unit (1-6): ");
            int unit = readIntStrict("Unit");

            manager.addCourse(code, title, unit);
            System.out.println("Course added successfully: " + code.trim().toUpperCase());

        } catch (InvalidCourseDataException | DuplicateCourseException e) {
            System.out.println("Could not add course -> " + e.getMessage());
        }
    }

    /**
     * Reads an integer from the console, re-prompting on bad input instead
     * of throwing an unhandled exception up the call stack.
     */
    private static int readIntStrict(String fieldName) {
        while (true) {
            String raw = scanner.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.print(fieldName + " must be a whole number. Try again: ");
            }
        }
    }

    // ---------------------------------------------------------------
    // 2. VIEW ALL COURSES
    // ---------------------------------------------------------------
    private static void handleViewAll() {
        List<Course> all = manager.getAllCourses();
        if (all.isEmpty()) {
            System.out.println("No courses recorded yet.");
            return;
        }
        System.out.println("\nCODE       | TITLE                               | UNITS");
        System.out.println("-------------------------------------------------------------");
        for (Course c : all) {
            System.out.println(c);
        }
        // recursiveCount() demonstrates recursion again, independent of the loop above
        System.out.println("-------------------------------------------------------------");
        System.out.println("Total courses recorded: " + manager.recursiveCount(all));
    }

    // ---------------------------------------------------------------
    // 3. SEARCH COURSE BY CODE (uses CourseManager's recursive search)
    // ---------------------------------------------------------------
    private static void handleSearch() {
        System.out.print("Enter course code to search for: ");
        String code = scanner.nextLine();
        try {
            Course found = manager.searchByCode(code);
            System.out.println("Found: " + found);
        } catch (CourseNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // 4. COMPUTE TOTAL UNITS
    // ---------------------------------------------------------------
    private static void handleTotalUnits() {
        if (manager.isEmpty()) {
            System.out.println("No courses recorded yet, so total units = 0.");
            return;
        }
        System.out.println("Total units currently recorded: " + manager.computeTotalUnits());
    }

    // ---------------------------------------------------------------
    // 5. SAVE TO FILE
    // ---------------------------------------------------------------
    private static void handleSave() {
        try {
            manager.saveToFile();
            System.out.println("Courses saved successfully to courses.txt");
        } catch (IOException e) {
            System.out.println("Failed to save courses -> " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // 6. LOAD FROM FILE
    // ---------------------------------------------------------------
    private static void handleLoad() {
        try {
            manager.loadFromFile();
            System.out.println("Courses loaded successfully from courses.txt");
        } catch (IOException e) {
            System.out.println("Failed to load courses -> " + e.getMessage());
        }
    }
}
