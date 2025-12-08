package uk.ac.ucl.comp0010.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.StudentRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class StudentControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private StudentRepository studentRepository;

  @Autowired
  private ObjectMapper objectMapper;

  private Student testStudent;

  @BeforeEach
  void setUp() {
    studentRepository.deleteAll();
    testStudent = new Student(1L, "James", "Wang", "JamesW", "jw@outlook.com");
    studentRepository.save(testStudent);
  }

  @AfterEach
  void tearDown() {
    studentRepository.deleteAll();
  }

  @Test
  void testGetStudentById_SdrEndpoint() throws Exception {
    mockMvc.perform(get("/sdr/students/" + testStudent.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.userName", is("JamesW")))
        .andExpect(jsonPath("$.firstName", is("James")));
  }

  @Test
  void testGetAllStudents_SdrEndpoint() throws Exception {
    mockMvc.perform(get("/sdr/students"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$._embedded.students[0].userName", is("JamesW")));
  }

  @Test
  void testCreateStudent_SdrEndpoint() throws Exception {
    Student newStudent = new Student(2L, "Peter", "Zhang", "PeterZ", "pz@outlook.com");
    String studentJson = objectMapper.writeValueAsString(newStudent);

    mockMvc.perform(post("/sdr/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(studentJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.userName", is("PeterZ")));
  }


  @Test
  void testDeleteStudent_SdrEndpoint() throws Exception {
    mockMvc.perform(delete("/sdr/students/" + testStudent.getId()))
        .andExpect(status().isNoContent());

    assertFalse(studentRepository.findById(testStudent.getId()).isPresent());
  }

  @Test
  void testCreateStudent_FailsWhenUsernameAlreadyExists() throws Exception {
    Student duplicateStudent = new Student(2L, "New", "Student", "JamesW", "ns@outlook.com");
    String studentJson = objectMapper.writeValueAsString(duplicateStudent);

    mockMvc.perform(post("/sdr/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(studentJson))
        // Expect to get 409 Conflict Code
        .andExpect(status().isConflict());
  }

  @Test
  void testCreateStudent_FailsWhenIdIsNull() throws Exception {

    Map<String, String> badStudent = new HashMap<>();
    badStudent.put("id", null); // ID is null
    badStudent.put("firstName", "Null");
    badStudent.put("lastName", "Id");
    badStudent.put("userName", "nullid");
    badStudent.put("email", "nullid@outlook.com");

    String studentJson = objectMapper.writeValueAsString(badStudent);

    mockMvc.perform(post("/sdr/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(studentJson))
        // Expect 400 Bad Request
        .andExpect(status().isBadRequest())
        .andExpect(content().string(containsString("Student ID is required and cannot be null.")));
  }

  @Test
  void testCreateStudent_FailsWhenUsernameIsNull() throws Exception {
    Map<String, Object> badStudent = new HashMap<>();
    badStudent.put("id", 2L);
    badStudent.put("firstName", "No");
    badStudent.put("lastName", "User");
    badStudent.put("userName", null);
    badStudent.put("email", "nouser@test.com");

    String studentJson = objectMapper.writeValueAsString(badStudent);

    mockMvc.perform(post("/sdr/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(studentJson))
        .andExpect(status().isBadRequest())
        .andExpect(content().string(containsString("Username cannot be empty")));
  }

  @Test
  void testCreateStudent_FailsWhenIdAlreadyExists() throws Exception {
    Map<String, Object> badStudent = new HashMap<>();
    badStudent.put("id", 1L);
    badStudent.put("firstName", "Duplicate");
    badStudent.put("lastName", "Id");
    badStudent.put("userName", "dupeid");
    badStudent.put("email", "dupeid@outlook.com");

    String studentJson = objectMapper.writeValueAsString(badStudent);

    mockMvc.perform(post("/sdr/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(studentJson))
        .andExpect(status().isBadRequest()) // 400
        .andExpect(content().string(containsString("Student ID 1 already exists.")));
  }

  @Test
  void testCreateStudent_FailsWhenUsernameIsEmpty() throws Exception {
    Map<String, Object> badStudent = new HashMap<>();
    badStudent.put("id", 3L);
    badStudent.put("firstName", "Empty");
    badStudent.put("lastName", "User");
    badStudent.put("userName", "");
    badStudent.put("email", "emptyuser@test.com");

    String studentJson = objectMapper.writeValueAsString(badStudent);

    mockMvc.perform(post("/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(studentJson))
        .andExpect(status().isBadRequest())
        .andExpect(content().string(containsString("Username cannot be empty")));
  }

  @Test
  void testCreateStudent_FailsWhenUsernameIsBlank() throws Exception {
    Map<String, Object> badStudent = new HashMap<>();
    badStudent.put("id", 4L);
    badStudent.put("firstName", "Blank");
    badStudent.put("lastName", "User");
    badStudent.put("userName", "   ");
    badStudent.put("email", "blankuser@test.com");

    String studentJson = objectMapper.writeValueAsString(badStudent);

    mockMvc.perform(post("/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(studentJson))
        .andExpect(status().isBadRequest())
        .andExpect(content().string(containsString("Username cannot be empty")));
  }

}
