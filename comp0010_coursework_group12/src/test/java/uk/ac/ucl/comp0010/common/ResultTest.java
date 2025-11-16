package uk.ac.ucl.comp0010.common;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.enums.ResultCode;

class ResultTest {

  @Test
  void testSuccessWithoutDataPayload() {
    Result<Void> result = Result.success();

    assertEquals(ResultCode.SUCCESS.getCode(), result.getCode());
    assertEquals(ResultCode.SUCCESS.getMessage(), result.getMessage());
    assertNull(result.getData());
  }

  @Test
  void testSuccessWithDataPayload() {
    Result<String> result = Result.success("<data payload>");

    assertEquals(ResultCode.SUCCESS.getCode(), result.getCode());
    assertEquals(ResultCode.SUCCESS.getMessage(), result.getMessage());
    assertEquals("<data payload>", result.getData());
  }

  @Test
  void testFailureWithResultCode() {
    Result<Void> result = Result.failure(ResultCode.UNAUTHORIZED);

    assertEquals(ResultCode.UNAUTHORIZED.getCode(), result.getCode());
    assertEquals(ResultCode.UNAUTHORIZED.getMessage(), result.getMessage());
    assertNull(result.getData());
  }

  @Test
  void testFailureWithCustomMessage() {
    Result<Void> result = Result.failure(ResultCode.USERNAME_ALREADY_EXISTS, "custom message");

    assertEquals(ResultCode.USERNAME_ALREADY_EXISTS.getCode(), result.getCode());
    assertEquals("custom message", result.getMessage());
    assertNull(result.getData());
  }
}