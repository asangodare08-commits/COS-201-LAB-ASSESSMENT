/**
 * Course.java
 * Represents a single course a student is registered for.
 * Demonstrates: encapsulation, constructors, getters/setters,
 * simple string processing (trim + uppercase) and input validation.
 */
public class Course {

    private String courseCode;   // e.g. "COS201"
    private String courseTitle;  // e.g. "Programming I"
    private int unit;            // e.g. 3

    public Course(String courseCode, String courseTitle, int unit) throws InvalidCourseDataException {
        setCourseCode(courseCode);
        setCourseTitle(courseTitle);
        setUnit(unit);
    }

    // ---------- Getters ----------
    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public int getUnit() {
        return unit;
    }

    // ---------- Setters (with validation / string processing) ----------
    public void setCourseCode(String courseCode) throws InvalidCourseDataException {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new InvalidCourseDataException("Course code cannot be empty.");
        }
        // Normalise: trim whitespace and store in upper case (e.g. "cos201" -> "COS201")
        this.courseCode = courseCode.trim().toUpperCase();
    }

    public void setCourseTitle(String courseTitle) throws InvalidCourseDataException {
        if (courseTitle == null || courseTitle.trim().isEmpty()) {
            throw new InvalidCourseDataException("Course title cannot be empty.");
        }
        // Normalise spacing (collapses multiple inner spaces) and trims
        this.courseTitle = courseTitle.trim().replaceAll("\\s+", " ");
    }

    public void setUnit(int unit) throws InvalidCourseDataException {
        if (unit <= 0 || unit > 6) {
            throw new InvalidCourseDataException("Course unit must be a whole number between 1 and 6.");
        }
        this.unit = unit;
    }

    /**
     * Converts this course into a single CSV line for saving to file.
     * Format: CODE,TITLE,UNIT
     */
    public String toFileLine() {
        return courseCode + "," + courseTitle + "," + unit;
    }

    /**
     * Rebuilds a Course object from a CSV line previously produced by toFileLine().
     */
    public static Course fromFileLine(String line) throws InvalidCourseDataException {
        String[] parts = line.split(",");
        if (parts.length != 3) {
            throw new InvalidCourseDataException("Malformed line in save file: " + line);
        }
        int unitValue;
        try {
            unitValue = Integer.parseInt(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new InvalidCourseDataException("Unit value is not a valid number in line: " + line);
        }
        return new Course(parts[0], parts[1], unitValue);
    }

    @Override
    public String toString() {
        return String.format("%-10s | %-35s | %d unit(s)", courseCode, courseTitle, unit);
    }
}
