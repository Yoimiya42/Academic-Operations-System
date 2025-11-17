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

  // 用 @MockBean 注入假的 RegistrationService，让 Spring MVC 能正常启动 controller
  @MockBean
  private RegistrationService registrationService;

  @Test
  @DisplayName("POST /registrations 正常创建 registration，返回 201，并调用 service.addRegistration")
  void addRegistration_shouldReturn201AndCallService() throws Exception {

    mockMvc.perform(
            post("/registrations")
                .param("userName", "alice")
                .param("moduleCode", "CS101")
        )
        .andExpect(status().isCreated());

    // 校验 service 被正确调用
    verify(registrationService, times(1))
        .addRegistration("alice", "CS101");
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  @DisplayName("POST /registrations 缺少参数时，返回 400，并且不会调用 service")
  void addRegistration_missingParams_shouldReturn400() throws Exception {
    mockMvc.perform(
            post("/registrations")
            // 不传 userName / moduleCode
        )
        .andExpect(status().isBadRequest());

    verifyNoInteractions(registrationService);
  }

  @Test
  @DisplayName("DELETE /registrations 正常删除 registration，返回 204，并调用 service.deleteRegistration")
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
  @DisplayName("DELETE /registrations 缺少参数时，返回 400，并且不会调用 service")
  void deleteRegistration_missingParams_shouldReturn400() throws Exception {
    mockMvc.perform(
            delete("/registrations")
            // 不传参数
        )
        .andExpect(status().isBadRequest());

    verifyNoInteractions(registrationService);
  }
}
