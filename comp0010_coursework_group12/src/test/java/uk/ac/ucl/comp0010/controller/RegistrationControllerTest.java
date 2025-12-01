package uk.ac.ucl.comp0010.controller;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.context.annotation.Import;
import uk.ac.ucl.comp0010.config.TestSecurityConfig;
import uk.ac.ucl.comp0010.service.RegistrationService;
import uk.ac.ucl.comp0010.model.Registration;

import java.util.Collections;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;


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
  @Test
  @DisplayName("GET /registrations/student/{userName} returns 200 and calls service.getStudentRegistrations")
  void getStudentRegistrations_shouldReturn200AndCallService() throws Exception {
    // 准备一个空集合就够了，不依赖 Registration 的具体结构
    Set<Registration> registrations = Collections.emptySet();
    when(registrationService.getStudentRegistrations("alice"))
        .thenReturn(registrations);

    mockMvc.perform(
            get("/registrations/student/{userName}", "alice")
        )
        .andExpect(status().isOk())
        // service 返回空 Set 时，JSON 应该是 []
        .andExpect(content().json("[]"));

    verify(registrationService, times(1))
        .getStudentRegistrations("alice");
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  @DisplayName("GET /registrations/module/{moduleCode} returns 200 and calls service.getModuleRegistrations")
  void getModuleRegistrations_shouldReturn200AndCallService() throws Exception {
    Set<Registration> registrations = Collections.emptySet();
    when(registrationService.getModuleRegistrations("CS101"))
        .thenReturn(registrations);

    mockMvc.perform(
            get("/registrations/module/{moduleCode}", "CS101")
        )
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));

    verify(registrationService, times(1))
        .getModuleRegistrations("CS101");
    verifyNoMoreInteractions(registrationService);
  }
}
