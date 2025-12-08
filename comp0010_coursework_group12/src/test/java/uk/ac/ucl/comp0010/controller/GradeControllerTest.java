package uk.ac.ucl.comp0010.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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

/**
 * Tests for {@link GradeController}.
 *
 * @author Fangming Luan
 */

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

  @Test
  @DisplayName("POST/admin/grades - createGrade (return 201)")
  void testCreateGrade() throws Exception {
    when(gradeService.createGrade(any(GradeRequestDto.class)))
        .thenReturn(gradeResponseDto);

    mockMvc.perform(
        post("/admin/grades")
            .contentType("application/json")
            .content(objectMapper.writeValueAsString(gradeRequestDto))
    )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.gradeId").value(10L))
        .andExpect(jsonPath("$.data.score").value(99))
        .andExpect(jsonPath("$.data.studentId").value(42L))
        .andExpect(jsonPath("$.data.studentName").value("Fangming Luan"))
        .andExpect(jsonPath("$.data.moduleCode").value("COMP0010"))
        .andExpect(jsonPath("$.data.moduleName").value("Software Engineering"));

    verify(gradeService, times(1)).
        createGrade(any(GradeRequestDto.class));
  }

  @Test
  @DisplayName("GET/admin/grades/{gradeId} readGrade (returnn 200)")
  void testReadGrade() throws Exception {
    when(gradeService.readGrade(10L)).thenReturn(gradeResponseDto);

    mockMvc.perform(get("/admin/grades/10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.gradeId").value(10L))
        .andExpect(jsonPath("$.data.score").value(99))
        .andExpect(jsonPath("$.data.studentId").value(42L))
        .andExpect(jsonPath("$.data.studentName").value("Fangming Luan"))
        .andExpect(jsonPath("$.data.moduleCode").value("COMP0010"))
        .andExpect(jsonPath("$.data.moduleName").value("Software Engineering"));

    verify(gradeService, times(1)).readGrade(10L);
  }

  @Test
  @DisplayName("PUT/admin/grades/{gradeId} updateGrade (return 200)")
  void testUpdateGrade() throws Exception {
    GradeResponseDto updated = new GradeResponseDto(
        10L,
        100,         // updated score
        student.getId(),
        student.getFirstName() + " " + student.getLastName(),
        module.getCode(),
        module.getName()
    );

    when(gradeService.updateGrade(eq(10L), any())).thenReturn(updated);

    mockMvc.perform(
            put("/admin/grades/10")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(gradeRequestDto))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.score").value(100));

    verify(gradeService).updateGrade(eq(10L), any());
  }

  @Test
  @DisplayName("DELETE/admin/grades/{gradeId} deleteGrade (return 204)")
  void testDeleteGrade() throws Exception {
    mockMvc.perform(delete("/admin/grades/10"))
            .andExpect(status().isNoContent());

    verify(gradeService).deleteGrade(10L);
  }

  @Test
  @DisplayName("GET/admin/grades?studentId=42 - list by student")
  void testListByStudent() throws Exception {

    when(gradeService.listGradesByStudent(42L))
        .thenReturn(List.of(gradeResponseDto));

    mockMvc.perform(get("/admin/grades").param("studentId", "42"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].studentId").value(42L));

    verify(gradeService).listGradesByStudent(42L);
  }

  @Test
  @DisplayName("GET/admin/grades?ModuleCode=COMP0010 - list by module")
  void testListByModule() throws Exception {

    when(gradeService.listGradesByModule("COMP0010"))
        .thenReturn(List.of(gradeResponseDto));

    mockMvc.perform(get("/admin/grades").param("moduleCode", "COMP0010"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].moduleCode").value("COMP0010"));

    verify(gradeService).listGradesByModule("COMP0010");
  }

  @Test
  @DisplayName("GET/admin/grades - list all")
  void testListAll() throws Exception {

    when(gradeService.listAllGrades())
        .thenReturn(List.of(gradeResponseDto));

    mockMvc.perform(get("/admin/grades"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].gradeId").value(10L));

    verify(gradeService).listAllGrades();
  }

  @Test
  @DisplayName("GET/student/me/grades - list by username (Principal)")
  void testGetMyGrades() throws Exception {
    String username = "Yoimiya";

    java.security.Principal mockPrincipal = org.mockito.Mockito.mock(java.security.Principal.class);
    when(mockPrincipal.getName()).thenReturn(username);

    when(gradeService.listGradesByUsername(username))
        .thenReturn(List.of(gradeResponseDto));

    mockMvc.perform(get("/student/me/grades")
            .principal(mockPrincipal))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].gradeId").value(10L))
        .andExpect(jsonPath("$[0].score").value(99))
        .andExpect(jsonPath("$[0].moduleCode").value("COMP0010"))
        .andExpect(jsonPath("$[0].studentName").value("Fangming Luan"));

    verify(gradeService, times(1)).listGradesByUsername(username);
  }

}