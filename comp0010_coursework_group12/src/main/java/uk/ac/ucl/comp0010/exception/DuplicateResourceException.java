package uk.ac.ucl.comp0010.exception;

/**
 * Exception thrown when an attempt is made to create or update a resource
 * that violates a uniqueness constraint. For example, trying to create
 * a Grade for a student and module combination where one already exists.
 *
 * @author Fangming Luan
 */

public class DuplicateResourceException extends RuntimeException {

  public DuplicateResourceException(String message) {
    super(message);
  }
}
