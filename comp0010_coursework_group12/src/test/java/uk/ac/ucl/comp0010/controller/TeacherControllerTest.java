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

    grade = createGradeEntity(student, module, 10L, 78);
  }

  private Grade createGradeEntity(Student student, Module module, Long gradeId, Integer score)
      throws IllegalAccessException, NoSuchFieldException {
    Grade grade = new Grade(score, module);
    Field idField = Grade.class.getDeclaredField("id");
    idField.setAccessible(true);
    idField.set(grade, gradeId);
    student.addGrade(grade);
    return grade;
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
  void testGetModuleGrades() throws Exception {
    mockMvc.perform(get("/teachers/me/modules/COMP1234/grades")
            .principal(() -> "teacherA"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].score").value(78))
        .andExpect(jsonPath("$.data[0].studentId").value(99));
  }
}