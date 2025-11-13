package uk.ac.ucl.comp0010.exception;

/**
 * When module not found, throw this exception.
 */
public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String message) {
        super(message);
    }
}
