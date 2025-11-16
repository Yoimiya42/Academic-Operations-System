package uk.ac.ucl.comp0010.common;

import lombok.AllArgsConstructor;
import lombok.Getter;
import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Generic response wrapper used to ensure consistent API response format across
 * the entire system.
 *
 * <p>
 * This class represents the unified structure returned by all
 * REST controllers, containing a status code, descriptive message,
 * and an optional data payload.
 * </p>
 *
 * @param <T> the type of the data payload
 * @author Fangming Luan
 */

@Getter
@AllArgsConstructor
public class Result<T> {

  // Business status code.
  private Integer code;

  // Human-readable message describing the success or failure.
  private String message;

  // Business data returned from the controller.
  private T data;

  /**
   * Create a successful Result WITHOUT data payload.
   *
   * @param <T> the type of the data payload
   * @return a Result representing success
   */
  public static <T> Result<T> success() {
    return new Result<>(ResultCode.SUCCESS.getCode(),
            ResultCode.SUCCESS.getMessage(),
            null);
  }

  /**
   * Create a successful Result WITH data payload.
   *
   * @param data the data to return
   * @param <T>  the type of the data payload
   * @return a Result representing success
   */
  public static <T> Result<T> success(T data) {
    return new Result<>(ResultCode.SUCCESS.getCode(),
            ResultCode.SUCCESS.getMessage(),
            data);
  }

  /**
   * Create a failure Result based on an enum constant.
   *
   * @param resultCode business status code predefined in {@link ResultCode}
   * @param <T>        the type of the data payload
   * @return a Result representing failure
   */
  public static <T> Result<T> failure(ResultCode resultCode) {
    return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
  }

  /**
   * Create a failure Result based on an enum constant and custom message.
   *
   * @param resultCode business status code predefined in {@link ResultCode}
   * @param message    custom message
   * @param <T>        the type of the data payload
   * @return a Result representing failure
   */
  public static <T> Result<T> failure(ResultCode resultCode, String message) {
    return new Result<>(resultCode.getCode(), message, null);
  }
}
