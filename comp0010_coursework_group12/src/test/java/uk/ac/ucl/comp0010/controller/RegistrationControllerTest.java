package uk.ac.ucl.comp0010.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.service.RegistrationService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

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
  @MockitoBean
  private RegistrationService registrationService;

  @Test
  @DisplayName("POST /admin/registrations creates registration, return 201, and call service.addRegistration")
  void addRegistration_shouldReturn201AndCallService() throws Exception {

    String json = """
    {
      "userName": "alice",
      "moduleCode": "CS101"
    }
    """;

    mockMvc.perform(
            post("/admin/registrations")
                .contentType(APPLICATION_JSON)
                .content(json)
        )
        .andExpect(status().isCreated());

    verify(registrationService, times(1))
        .addRegistration("alice", "CS101");
    verifyNoMoreInteractions(registrationService);
  }

  @Test
  @DisplayName("POST /admin/registrations lacks para, return 400 without calling service")
  void addRegistration_missingParams_shouldReturn400() throws Exception {
    mockMvc.perform(
            post("/admin/registrations")
            // no userName / moduleCode
        )
        .andExpect(status().isBadRequest());

    verifyNoInteractions(registrationService);
  }

  @Test
  @DisplayName("DELETE /admin/registrations deletes registration, return 204, and call service.deleteRegistration")
  void deleteRegistration_shouldReturn204AndCallService() throws Exception {

    String json = """
    {
      "userName": "alice",
      "moduleCode": "CS101"
    }
    """;

    mockMvc.perform(
            delete("/admin/registrations")
                .contentType(APPLICATION_JSON)
                .content(json)
        )
        .andExpect(status().isNoContent());

    verify(registrationService, times(1))
        .deleteRegistration("alice", "CS101");
    verifyNoMoreInteractions(registrationService);
  }


  @Test
  @DisplayName("when DELETE /admin/registrations lacks para, return 400 without calling service")
  void deleteRegistration_missingParams_shouldReturn400() throws Exception {
    mockMvc.perform(
            delete("/admin/registrations")
        )
        .andExpect(status().isBadRequest());

    verifyNoInteractions(registrationService);
  }


  @Test
  @DisplayName("GET /admin/registrations/student/{userName} should return list of DTOs")
  void getStudentRegistrations_shouldReturnListOfDtos() throws Exception {
    // mock Student and Modules
    Student student = mock(Student.class);
    when(student.getUserName()).thenReturn("charlie");

    Module module1 = mock(Module.class);
    when(module1.getCode()).thenReturn("COMP0001");

    Module module2 = mock(Module.class);
    when(module2.getCode()).thenReturn("COMP0002");

    // mock Registrations
    Registration reg1 = mock(Registration.class);
    when(reg1.getStudent()).thenReturn(student);
    when(reg1.getModule()).thenReturn(module1);

    Registration reg2 = mock(Registration.class);
    when(reg2.getStudent()).thenReturn(student);
    when(reg2.getModule()).thenReturn(module2);

    Set<Registration> registrations = Set.of(reg1, reg2);

    when(registrationService.getStudentRegistrations(eq("charlie")))
        .thenReturn(registrations);

    mockMvc
        .perform(get("/admin/registrations/student/charlie"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[?(@.userName=='charlie')]").exists())
        .andExpect(jsonPath("$[?(@.moduleCode=='COMP0001')]").exists())
        .andExpect(jsonPath("$[?(@.moduleCode=='COMP0002')]").exists());
  }

  @Test
  @DisplayName("GET /admin/registrations/student/{userName} should return empty list when none")
  void getStudentRegistrations_whenEmpty_shouldReturnEmptyList() throws Exception {
    when(registrationService.getStudentRegistrations(eq("nobody")))
        .thenReturn(Set.of());

    mockMvc
        .perform(get("/admin/registrations/student/nobody"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  @DisplayName("GET /admin/registrations/module/{moduleCode} should return list of DTOs")
  void getModuleRegistrations_shouldReturnListOfDtos() throws Exception {
    // mock Students
    Student student1 = mock(Student.class);
    when(student1.getUserName()).thenReturn("alice");

    Student student2 = mock(Student.class);
    when(student2.getUserName()).thenReturn("bob");

    // mock Module
    Module module = mock(Module.class);
    when(module.getCode()).thenReturn("COMP9999");

    // mock Registrations
    Registration reg1 = mock(Registration.class);
    when(reg1.getStudent()).thenReturn(student1);
    when(reg1.getModule()).thenReturn(module);

    Registration reg2 = mock(Registration.class);
    when(reg2.getStudent()).thenReturn(student2);
    when(reg2.getModule()).thenReturn(module);

    Set<Registration> registrations = Set.of(reg1, reg2);

    when(registrationService.getModuleRegistrations(eq("COMP9999")))
        .thenReturn(registrations);

    mockMvc
        .perform(get("/admin/registrations/module/COMP9999"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[?(@.moduleCode=='COMP9999')]").exists())
        .andExpect(jsonPath("$[?(@.userName=='alice')]").exists())
        .andExpect(jsonPath("$[?(@.userName=='bob')]").exists());
  }

  @Test
  @DisplayName("GET /admin/registrations/module/{moduleCode} should return empty list when none")
  void getModuleRegistrations_whenEmpty_shouldReturnEmptyList() throws Exception {
    when(registrationService.getModuleRegistrations(eq("EMPTY")))
        .thenReturn(Set.of());

    mockMvc
        .perform(get("/admin/registrations/module/EMPTY"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }
}

