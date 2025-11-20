package uk.ac.ucl.comp0010.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.dto.GradeRequestDto;
import uk.ac.ucl.comp0010.dto.GradeResponseDto;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.service.GradeService;


@WebMvcTest(controllers = GradeController.class)
@AutoConfigureMockMvc(addFilters = false)
class GradeControllerTest {

  @Autowired
  MockMvc mockMvc;

  @Autowired
  ObjectMapper objectMapper;

  @MockitoBean
  GradeService gradeService;

  private GradeRequestDto gradeRequestDto;
  private GradeResponseDto gradeResponseDto;
  private Student student;
  private Module module;

  @BeforeEach
  void setUp() {
    student = new Student(
        42L,
        "Fangming",
        "Luan",
        "Yoimiya",
        "yoimiyacyy@gamil.com"
    );

    module = new Module(
        "Software Engineering",
        "COMP0010",
        true
    );

    gradeRequestDto = new GradeRequestDto(
        student.getId(),      // 42L
        module.getCode(),     // COMP0010
        99                    // score
    );

    gradeResponseDto = new GradeResponseDto(
        10L,                  // grade id
        99,                   // score
        student.getId(),      // 42L
        student.getFirstName() + " " + student.getLastName(),  // Fangming Luan
        module.getCode(),     // COMP0010
        module.getName()      // Software Engineering
    );
  }
}