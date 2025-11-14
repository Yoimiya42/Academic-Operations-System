package uk.ac.ucl.comp0010.common;

import lombok.Data;
import lombok.AllArgsConstructor;

/**
 * Generic response wrapper used to ensure consistent API response format across
 * the entire system.
 *
 * <p>
 *   This class represents the unified structure returned by all
 *   REST controllers, containing a status code, descriptive message,
 *   and an optional data payload.
 * </p>
 * @param <T> the type of the data payload
 *
 * @author Fangming Luan
 */

@Data
@AllArgsConstructor
public class Result<T> {

	// Business status code.
	private Integer code;

	// Human-readable message describing the success or failure.
	private String message;

	// Business data returned from the controller.
	private T data;


	public static <T> Result<T> success() {
		return null;
	}

	public static <T> Result<T> success(T data) {
		return null;
	}

}
