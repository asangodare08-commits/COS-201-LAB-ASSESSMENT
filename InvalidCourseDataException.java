/**
 * Thrown when a course code, title, or unit value fails validation
 * (e.g. empty title, unit out of range, corrupted line in the save file).
 */
public class InvalidCourseDataException extends Exception {
    public InvalidCourseDataException(String message) {
        super(message);
    }
}
