/**
 * Thrown when a search operation cannot locate a course with the given code.
 */
public class CourseNotFoundException extends Exception {
    public CourseNotFoundException(String message) {
        super(message);
    }
}
