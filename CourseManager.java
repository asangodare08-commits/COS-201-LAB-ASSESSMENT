import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CourseManager.java
 * Holds the in-memory list of courses and provides all the operations
 * required by the assignment: add, view, search, total units, save, load.
 *
 * Demonstrates:
 *  - Use of a manageable internal structure (ArrayList<Course>)
 *  - Iteration (for-each loops in displayAll / computeTotalUnits / saveToFile)
 *  - Recursion (recursiveSearch and recursiveCount below)
 *  - Exception handling (custom + built-in exceptions)
 *  - File reading/writing
 */
public class CourseManager {

    private final List<Course> courses = new ArrayList<>();
    private static final String DEFAULT_FILE_NAME = "courses.txt";

    // ---------------------------------------------------------------
    // 1. ADD COURSE
    // ---------------------------------------------------------------
    public void addCourse(String code, String title, int unit)
            throws InvalidCourseDataException, DuplicateCourseException {

        // Build the course first -> triggers validation inside Course's setters
        Course newCourse = new Course(code, title, unit);

        // Prevent duplicate course codes (case-insensitive, since Course normalises to upper case)
        for (Course c : courses) {
            if (c.getCourseCode().equals(newCourse.getCourseCode())) {
                throw new DuplicateCourseException(
                        "A course with code " + newCourse.getCourseCode() + " already exists.");
            }
        }
        courses.add(newCourse);
    }

    // ---------------------------------------------------------------
    // 2. VIEW ALL COURSES (iteration)
    // ---------------------------------------------------------------
    public List<Course> getAllCourses() {
        return courses;
    }

    public boolean isEmpty() {
        return courses.isEmpty();
    }

    // ---------------------------------------------------------------
    // 3. SEARCH COURSE BY CODE (recursive feature)
    // ---------------------------------------------------------------
    /**
     * Public entry point for a recursive linear search through the course list.
     * Recursion is used here instead of a loop to satisfy the "recursive search"
     * requirement of the assignment.
     */
    public Course searchByCode(String code) throws CourseNotFoundException {
        if (code == null || code.trim().isEmpty()) {
            throw new CourseNotFoundException("Please provide a course code to search for.");
        }
        String target = code.trim().toUpperCase();
        Course result = recursiveSearch(courses, 0, target);
        if (result == null) {
            throw new CourseNotFoundException("No course found with code " + target + ".");
        }
        return result;
    }

    /**
     * Recursive helper: checks the course at 'index'; if it matches, returns it,
     * otherwise recurses on index + 1. Base case: index reaches the list size.
     */
    private Course recursiveSearch(List<Course> list, int index, String target) {
        if (index >= list.size()) {
            return null; // base case: reached the end without finding a match
        }
        if (list.get(index).getCourseCode().equals(target)) {
            return list.get(index); // base case: found it
        }
        return recursiveSearch(list, index + 1, target); // recursive step
    }

    /**
     * A second, smaller recursive utility: recursively counts how many
     * courses are currently stored (used by the menu's summary line).
     * Included to further demonstrate recursion beyond the search feature.
     */
    public int recursiveCount(List<Course> list) {
        if (list.isEmpty()) {
            return 0;
        }
        // Count the first element, then recurse on the rest of the list (sublist)
        return 1 + recursiveCount(list.subList(1, list.size()));
    }

    // ---------------------------------------------------------------
    // 4. COMPUTE TOTAL UNITS (iteration)
    // ---------------------------------------------------------------
    public int computeTotalUnits() {
        int total = 0;
        for (Course c : courses) {
            total += c.getUnit();
        }
        return total;
    }

    // ---------------------------------------------------------------
    // 5. SAVE TO FILE
    // ---------------------------------------------------------------
    public void saveToFile() throws IOException {
        saveToFile(DEFAULT_FILE_NAME);
    }

    public void saveToFile(String fileName) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Course c : courses) {
                writer.write(c.toFileLine());
                writer.newLine();
            }
        }
        // try-with-resources auto-closes the writer even if an exception occurs
    }

    // ---------------------------------------------------------------
    // 6. LOAD FROM FILE
    // ---------------------------------------------------------------
    public void loadFromFile() throws IOException {
        loadFromFile(DEFAULT_FILE_NAME);
    }

    /**
     * Loads courses from file, replacing the current in-memory list.
     * Skips (and reports) any malformed lines instead of crashing the program.
     */
    public void loadFromFile(String fileName) throws IOException {
        File file = new File(fileName);
        if (!file.exists()) {
            throw new FileNotFoundException("Save file '" + fileName + "' was not found.");
        }

        List<Course> loaded = new ArrayList<>();
        int lineNumber = 0;
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue; // skip blank lines
                try {
                    loaded.add(Course.fromFileLine(line));
                } catch (InvalidCourseDataException e) {
                    // Don't abort the whole load for one bad line; just skip and report it.
                    System.out.println("  [Warning] Skipped invalid line " + lineNumber + ": " + e.getMessage());
                    skipped++;
                }
            }
        }

        courses.clear();
        courses.addAll(loaded);

        if (skipped > 0) {
            System.out.println("  Loaded with " + skipped + " line(s) skipped due to errors.");
        }
    }
}
