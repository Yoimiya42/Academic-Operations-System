package uk.ac.ucl.comp0010.exception;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Tests the logic of GlobalExceptionHandler.
 * Uses StandaloneSetup to ensure testing only the handler itself,
 * without interference from Spring Boot default error pages.
 */
class GlobalExceptionHandlerTest {

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    GlobalExceptionHandler handler = new GlobalExceptionHandler();
    mockMvc = MockMvcBuilders.standaloneSetup(new ExceptionThrowingController())
        .setControllerAdvice(handler)
        .build();
  }

  @Test
  void testHandleBusinessException() throws Exception {
    mockMvc.perform(get("/test/business-exception"))
        .andExpect(status().isNotFound()) // 404 set by ResourceNotFoundException
        .andExpect(jsonPath("$.code", is(ResultCode.NOT_FOUND.getCode())))
        .andExpect(jsonPath("$.message", is("Specific resource missing")));
  }

  @Test
  void testHandleHttpMessageNotReadable() throws Exception {
    // Send malformed JSON string
    mockMvc.perform(post("/test/json-body")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{invalid-json"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("Request body is missing or malformed")));
  }

  @Test
  void testHandleIllegalArgument() throws Exception {
    mockMvc.perform(get("/test/illegal-argument"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", is("Invalid argument provided")));
  }

  @Test
  void testHandleMissingParams() throws Exception {
    // Do not pass required parameter 'requiredParam'
    mockMvc.perform(get("/test/missing-param"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("Missing required parameter: requiredParam")));
  }

  @Test
  void testHandleEntityNotFound() throws Exception {
    mockMvc.perform(get("/test/entity-not-found"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message", is("Resource not found (ID does not exist)")));
  }

  @Test
  void testHandleUnexpectedException() throws Exception {
    mockMvc.perform(get("/test/unexpected"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.code", is(ResultCode.INTERNAL_SERVER_ERROR.getCode())));
  }

  @Test
  void testHandleValidationException() throws Exception {
    mockMvc.perform(post("/test/validation")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("must not be null")));
  }

  @Test
  void testHandleResourceAlreadyExists_DefaultConstructor() throws Exception {
    mockMvc.perform(get("/test/conflict-default"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code", is(ResultCode.RESOURCE_ALREADY_EXISTS.getCode())));
  }


  // Internal helper controller which is used only to throw various exceptions
  @RestController
  static class ExceptionThrowingController {

    @GetMapping("/test/business-exception")
    public void throwBusiness() {
      throw new ResourceNotFoundException(ResultCode.NOT_FOUND, "Specific resource missing");
    }

    @GetMapping("/test/illegal-argument")
    public void throwIllegal() {
      throw new IllegalArgumentException("Invalid argument provided");
    }

    @GetMapping("/test/missing-param")
    public void throwMissingParam(@RequestParam("requiredParam") String param) {
      // Do nothing. If parameter is missing, Spring will throw MissingServletRequestParameterException.
    }

    @GetMapping("/test/entity-not-found")
    public void throwEntityNotFound() {
      throw new EntityNotFoundException("DB entity missing");
    }

    @GetMapping("/test/unexpected")
    public void throwUnexpected() {
      throw new RuntimeException("Something exploded");
    }

    @GetMapping("/test/conflict-default")
    public void throwConflictDefault() {
      throw new ResourceAlreadyExistsException(ResultCode.RESOURCE_ALREADY_EXISTS);
    }

    @PostMapping("/test/json-body")
    public void receiveJson(@RequestBody TestDto dto) {
      // Used for testing JSON parsing errors
    }

    @PostMapping("/test/validation")
    public void validateDto(@RequestBody @Valid TestDto dto) {
      // Used for testing Bean Validation
    }
  }

  static class TestDto {
    @NotNull(message = "must not be null")
    public String name;
  }
}
