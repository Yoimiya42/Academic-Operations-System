package uk.ac.ucl.comp0010.controller;

import uk.ac.ucl.comp0010.service.RegistrationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

@WebMvcTest(controllers = RegistrationController.class)
@AutoConfigureMockMvc(addFilters = false)
class RegistrationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  // use @MockBean to inject RegistrationService, for the Spring MVC to enable controller
  @MockBean
  private RegistrationService registrationService;

  @Test
  @DisplayName("POST /registrations creates registration,return 201, and call service.addRegistration")
  void addRegistration_shouldReturn201AndCallService() throws Exception {

    mockMvc.perform(
            post("/registrations")
                .param("userName", "alice")
                .param("moduleCode", "CS101")
        )
        .andExpect(status().isCreated());

    // check service correctly called
    verify(registrationService, times(1))
        .addRegistration("alice", "CS101");
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  @DisplayName("POST /registrations lacks para, return 400 without calling service")
  void addRegistration_missingParams_shouldReturn400() throws Exception {
    mockMvc.perform(
            post("/registrations")
            // no userName / moduleCode
        )
        .andExpect(status().isBadRequest());

    verifyNoInteractions(registrationService);
  }

  @Test
  @DisplayName("DELETE /registrations delete registration normally returns 204, and calls service.deleteRegistration")
  void deleteRegistration_shouldReturn204AndCallService() throws Exception {
    mockMvc.perform(
            delete("/registrations")
                .param("userName", "bob")
                .param("moduleCode", "CS202")
        )
        .andExpect(status().isNoContent());

    verify(registrationService, times(1))
        .deleteRegistration("bob", "CS202");
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  @DisplayName("when DELETE /registrations lacks para, return 400 without calling service")
  void deleteRegistration_missingParams_shouldReturn400() throws Exception {
    mockMvc.perform(
            delete("/registrations")
        )
        .andExpect(status().isBadRequest());

    verifyNoInteractions(registrationService);
  }
}
