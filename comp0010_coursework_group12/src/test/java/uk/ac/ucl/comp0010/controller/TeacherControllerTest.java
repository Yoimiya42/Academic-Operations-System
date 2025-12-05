package uk.ac.ucl.comp0010.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import uk.ac.ucl.comp0010.model.*;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.repository.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class TeacherControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ModuleRepository moduleRepo;

  @Autowired
  private StudentRepository studentRepo;

  @Autowired
  private GradeRepository gradeRepo;

  @Autowired
  private ObjectMapper objectMapper;

  private Module module;
  private Student student;
  private Grade grade;

  @BeforeEach
  void setup() throws NoSuchFieldException, IllegalAccessException {
    module = new Module ("SWE", "COMP0010", true);
    module.setTeacherUsername("teacherA");
    moduleRepo.save(module);

    student = new Student(99L, "Alice", "Smith", "aliceS", "alice@test.com");
    studentRepo.save(student);

    grade = new Grade(78,module);
    student.addGrade(grade);
    gradeRepo.save(grade);
  }


  @Test
  void testGetMyModules() throws Exception {
    mockMvc.perform(get("/teachers/me/modules")
            .principal(() -> "teacherA"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].code").value("COMP0010"))
        .andExpect(jsonPath("$.data[0].name").value("SWE"));
  }

  @Test
  void testGetModuleGrades_Success() throws Exception {
    mockMvc.perform(get("/teachers/me/modules/COMP0010/grades")
            .principal(() -> "teacherA"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].score").value(78))
        .andExpect(jsonPath("$.data[0].studentId").value(99));
  }

  @Test
  void testGetModuleGrades_NotFound() throws Exception {
    String NON_EXISTENT_CODE = "NON_EXISTENT";

    mockMvc.perform(get("/teachers/me/modules/" + NON_EXISTENT_CODE + "/grades")
            .principal(() -> "teacherA"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("404002"))
        .andExpect(jsonPath("$.message").value("Module " + NON_EXISTENT_CODE + " not found"));
  }

  @Test
  void testGetModuleGrades_Forbidden() throws Exception {
    mockMvc.perform(get("/teachers/me/modules/COMP0010/grades")
            .principal(() -> "anotherTeacher"))
        .andExpect(status().isForbidden());
  }

  @Test
  void testUpdateGrade() throws Exception {

    String json = """
        {
            "score": 95,
            "studentId": 99,
            "moduleCode": "COMP0010"
        }
        """;

    mockMvc.perform(put("/teachers/me/modules/COMP0010/grades/" + grade.getId())
            .principal(() -> "teacherA")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.score").value(95));
  }

  @Test
  void testUpdateGrade_Forbidden() throws Exception {

    String json = """
        {
            "score": 95,
            "studentId": 99,
            "moduleCode": "COMP0010"
        }
        """;

    mockMvc.perform(put("/teachers/me/modules/COMP0010/grades/" + grade.getId())
            .principal(() -> "anotherTeacher")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isForbidden());
  }

}