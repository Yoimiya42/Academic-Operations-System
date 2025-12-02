package uk.ac.ucl.comp0010.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.service.ReportService;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class ReportControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ReportService reportService;

  @Test
  void testGetStudentAvgGrade_ReturnCorrectAvgGrade() throws Exception {
    Long studentId = 1L;
    Double expectedAvg = 87.5;

    when(reportService.computeStudentAvgGrade(studentId)).thenReturn(expectedAvg);

    mockMvc.perform(get("/api/report/students/" + studentId + "/average-grade"))
        .andExpect(status().isOk()) // 200
        .andExpect(jsonPath("$.studentId", is(studentId.intValue())))
        .andExpect(jsonPath("$.averageGrade", is(expectedAvg)));
  }

  @Test
  void testGetModuleAvgGrade_ReturnCorrectAvgGrade() throws Exception {
    String moduleCode = "COMP0010";
    Double expectedAvg = 90.0;

    when(reportService.computeModuleAvgGrade(moduleCode)).thenReturn(expectedAvg);

    // Act & Assert
    mockMvc.perform(get("/api/report/modules/" + moduleCode + "/average-grade"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.moduleCode", is(moduleCode)))
        .andExpect(jsonPath("$.averageGrade", is(expectedAvg)));
  }

  @Test
  void testGetStudentAvgGrade_Return404NotFoundStudent() throws Exception {
    Long studentId = 3L;

    when(reportService.computeStudentAvgGrade(studentId))
        .thenThrow(new ResourceNotFoundException(
            ResultCode.STUDENT_NOT_FOUND,
            "Student not found with id: " + studentId
        ));

    mockMvc.perform(get("/api/report/students/" + studentId + "/average-grade"))
        .andExpect(status().isNotFound()); // 404
  }

  @Test
  void testGetModuleAvgGrade_Return404NotFoundModule() throws Exception {
    String moduleCode = "COMP0000";

    when(reportService.computeModuleAvgGrade(moduleCode))
        .thenThrow(new ResourceNotFoundException(
            ResultCode.MODULE_NOT_FOUND,
            "Module not found with code: " + moduleCode
        ));

    mockMvc.perform(get("/api/report/modules/" + moduleCode + "/average-grade"))
        .andExpect(status().isNotFound());
  }

  @Test
  void testEmailStudentAvgGrade_Success() throws Exception{
    Long studentId = 1L;

    Double avgGrade = 87.5;

    when(reportService.computeAndEmailStudentAvgGrade(studentId)).thenReturn(avgGrade);

    mockMvc.perform(post("/api/report/students/" + studentId + "/email-average-grade"))
        .andExpect(status().isOk()) // 200
        .andExpect(jsonPath("$.studentId", is(studentId.intValue())))
        .andExpect(jsonPath("$.averageGrade", is(avgGrade)))
        .andExpect(jsonPath("$.message", is("Average grade calculated and email notification attempted.")));

    verify(reportService, times(1)).computeAndEmailStudentAvgGrade(studentId);

  }

  @Test
  void testEmailStudentAvgGrade_NoStudentFound() throws Exception {
    Long studentNotExistsId = 3L;
    String expectedMessage = "Student does not found with id: " + studentNotExistsId;

    when(reportService.computeAndEmailStudentAvgGrade(studentNotExistsId))
        .thenThrow(new ResourceNotFoundException(
            ResultCode.STUDENT_NOT_FOUND,
            "Student does not found with id: " + studentNotExistsId
        ));

    mockMvc.perform(post("/api/report/students/" + studentNotExistsId + "/email-average-grade"))
        .andExpect(status().isNotFound()) // 404
        .andExpect(jsonPath("$.message", is(expectedMessage)));

    verify(reportService, times(1)).computeAndEmailStudentAvgGrade(studentNotExistsId);

  }
}