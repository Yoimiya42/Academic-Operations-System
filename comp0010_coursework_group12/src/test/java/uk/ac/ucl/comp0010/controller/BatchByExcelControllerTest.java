package uk.ac.ucl.comp0010.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import uk.ac.ucl.comp0010.service.ExcelToGradesService;

@WebMvcTest(ExcelToGradesController.class)
@AutoConfigureMockMvc(addFilters = false)
class ExcelToGradesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  // Needed so the controller's constructor dependency can be satisfied,
  // even though this service is not used in the tested endpoint.
  @MockBean
  private ExcelToGradesService excelToGradesService;

  @Test
  void downloadExcelTemplate_returnsTemplateWithCorrectHeadersAndBody() throws Exception {
    // Act
    MvcResult result = mockMvc.perform(get("/excel-to-grades/excel-template"))
        // Assert basic HTTP status
        .andExpect(status().isOk())
        // Assert content type
        .andExpect(content().contentType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        // Assert Content-Disposition header
        .andExpect(header().string(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=ModuleGradebookTemplate.xlsx"))
        .andReturn();

    // Additional assertions on body content to improve coverage
    byte[] responseBody = result.getResponse().getContentAsByteArray();
    assertThat(responseBody).isNotNull();
    assertThat(responseBody.length)
        .as("Template XLSX file should not be empty")
        .isGreaterThan(0);
  }
}
