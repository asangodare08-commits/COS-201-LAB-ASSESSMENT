/**
 * Thrown when the user tries to add a course whose code already exists
 * in the current course list.
 */
public class DuplicateCourseException extends Exception {
    public DuplicateCourseException(String message) {
        super(message);
    }
}
