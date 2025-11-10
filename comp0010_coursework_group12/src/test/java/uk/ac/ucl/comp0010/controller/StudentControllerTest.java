package uk.ac.ucl.comp0010.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.dto.StudentCreateDto;
import uk.ac.ucl.comp0010.dto.StudentResponseDto;
import uk.ac.ucl.comp0010.exception.StudentNotFoundException;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.service.StudentService;

// tell WebMvcTest to exclude security config
@WebMvcTest(controllers = StudentController.class, excludeAutoConfiguration = {
    SecurityAutoConfiguration.class})
public class StudentControllerTest {
  @Autowired
  private MockMvc mockMvc; // mock send http request

  @Autowired
  private ObjectMapper objectMapper; // Java DTO to Json and vice versa

  @MockitoBean
  private StudentService studentService;

  private StudentCreateDto createDTO;
  private StudentResponseDto responseDTO;

  @BeforeEach
  void setUp() {
    Student student = new Student(1L, "James", "Wang", "JamesW", "jw@outlook.com");
    responseDTO = new StudentResponseDto(student);

    createDTO = new StudentCreateDto(1L, "James", "Wang", "JamesW", "jw@outlook.com");
  }

  @Test
  void whenCreateStudent_withValidDTO_shouldReturn201CreatedAndDTO() throws Exception {
    when(studentService.addStudent(any(StudentCreateDto.class)))
        .thenReturn(responseDTO);

    mockMvc.perform(post("/api/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(createDTO)))
        .andExpect(status().isCreated()) // HTTP code is 201
        .andExpect(jsonPath("$.id", is(1))) // JSON id is 1
        .andExpect(jsonPath("$.userName", is("JamesW"))); // JSON username is JamesW
  }

  @Test
  void whenGetStudentById_withExistingId_shouldReturn200OkAndDto() throws Exception {
    when(studentService.getStudentById(1L)).thenReturn(responseDTO);

    mockMvc.perform(get("/api/students/1"))
        .andExpect(status().isOk()) // HTTP code is 200
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.userName", is("JamesW")));
  }

  @Test
  void whenGetStudentById_withNonExistingId_shouldReturn404NotFound() throws Exception {
    Long id = 99L;
    when(studentService.getStudentById(id))
        .thenThrow(new StudentNotFoundException("Student Not Found with Id:" + id));

    mockMvc.perform(get("/api/students/{id}", id))
        .andExpect(status().isNotFound()); // HTTP code is 404
  }

  @Test
  void whenGetAllStudents_shouldReturn200OkAndDtoList() throws Exception {
    // Arrange
    List<StudentResponseDto> dtoList = List.of(responseDTO);
    when(studentService.getAllStudents()).thenReturn(dtoList);

    // Act & Assert
    mockMvc.perform(get("/api/students"))
        .andExpect(status().isOk()) // HTTP code is 200
        .andExpect(jsonPath("$", hasSize(1))) // JSON is a list with size 1
        .andExpect(jsonPath("$[0].userName", is("JamesW")));
  }



}
