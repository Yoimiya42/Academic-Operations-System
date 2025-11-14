package uk.ac.ucl.comp0010.enums;
import lombok.Getter;

/**
 * Enumeration of business-level status code and default messages.
 *
 * <p>
 *   Status codes follow the convention:
 * <ul>
 *   <li>0 - success </li>
 *   <li>400xxx - client/business-related errors </li>
 *   <li>500xxx - server errors </li>
 * </ul>
 * </p>
 *
 * @author Fangming Luan
 */

@Getter
public enum ResultCode {

	SUCCESS(0, "success"),

	BAD_REQUEST(400000, "Bad Request"),

	UNAUTHORIZED(401000, "Unauthorized"),

	USERNAME_ALREADY_EXISTS(400401, "User name already exists"),

	PASSWORD_INCORRECT(400402, "Password Incorrect"),

	/**
	 *  Define more enum constants here.
	 */
	;

	private final int code;
	private final String message;

	ResultCode(int code, String message) {
		this.code = code;
		this.message = message;
	}

}
