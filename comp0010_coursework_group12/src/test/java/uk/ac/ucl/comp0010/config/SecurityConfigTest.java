package uk.ac.ucl.comp0010.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void loginEndpoint_ShouldBeAccessibleWithoutAuthentication() throws Exception {
    mockMvc.perform(post("/auth/login"))
        .andExpect(status().is4xxClientError());
  }

  @Test
  @WithMockUser(username = "admin", authorities = {"ADMIN"})
  void adminEndpoint_ShouldAllowAdmin() throws Exception {
    mockMvc.perform(get("/admin/excel/template"))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "admin", authorities = {"ADMIN"})
  void sdrEndpoint_ShouldAllowAdmin() throws Exception {
    mockMvc.perform(get("/sdr/modules"))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "student", roles = {"STUDENT", "TEACHER"})
  void adminEndpoint_ShouldRejectStudentAndTeacher() throws Exception {
    mockMvc.perform(get("/admin/registrations/"))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(authorities = {"TEACHER"})
  void teacherEndpoint_ShouldAllowTeacher() throws Exception {
    mockMvc.perform(get("/teacher/me/modules"))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(roles = {"STUDENT"})
  void teacherEndpoint_ShouldRejectStudent() throws Exception {
    mockMvc.perform(get("/teacher/me/modules"))
        .andExpect(status().isForbidden());
  }


}