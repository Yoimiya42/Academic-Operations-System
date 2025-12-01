package uk.ac.ucl.comp0010.controller;

import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.dto.ExcelProcessResultDto;
import uk.ac.ucl.comp0010.service.ExcelToGradesService;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(ExcelToGradesController.class)
@AutoConfigureMockMvc(addFilters = false)
class ExcelToGradesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private ExcelToGradesService excelToGradesService;

  /**
   * Test GET /excel-to-grades/excel-template
   * - returns 200
   * - has Content-Disposition header with correct filename
   * - has correct content type
   *
   * NOTE: this assumes ModuleGradebookTemplate.xlsx is on the classpath
   * (e.g. in src/main/resources or src/test/resources).
   */
  @Test
  void downloadExcelTemplate_returnsFileAttachment() throws Exception {
    mockMvc.perform(get("/excel-to-grades/excel-template"))
        .andExpect(status().isOk())
        .andExpect(header().string(
            "Content-Disposition",
            containsString("attachment; filename=ModuleGradebookTemplate.xlsx")))
        .andExpect(content().contentType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
  }

  /**
   * Test POST /excel-to-grades/upload with empty file
   * - returns 400
   * - returns ExcelProcessResultDto with successCount 0 and error message "No file uploaded"
   */
  @Test
  void uploadExcel_emptyFile_returnsBadRequestWithErrorDto() throws Exception {
    MockMultipartFile emptyFile =
        new MockMultipartFile("file", "empty.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            new byte[0]);

    mockMvc.perform(multipart("/excel-to-grades/upload").file(emptyFile))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.successCount", is(0)))
        .andExpect(jsonPath("$.errors[0]", is("No file uploaded")));
  }

  /**
   * Test POST /excel-to-grades/upload with a non-empty file:
   * - mocks service to return a specific ExcelProcessResultDto
   * - verifies 200 OK and JSON body matches the mocked result
   */
  @Test
  void uploadExcel_validFile_callsServiceAndReturnsResultDto() throws Exception {
    // Mock service result
    ExcelProcessResultDto dto =
        new ExcelProcessResultDto(2, List.of("Row 3 ignored", "Row 5 ignored"));
    given(excelToGradesService.processExcel(any(InputStream.class))).willReturn(dto);

    // Fake non-empty Excel file (content doesn't matter here)
    byte[] fakeContent = "fake excel bytes".getBytes();
    MockMultipartFile excelFile =
        new MockMultipartFile("file", "grades.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            fakeContent);

    mockMvc.perform(multipart("/excel-to-grades/upload").file(excelFile))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.successCount", is(2)))
        .andExpect(jsonPath("$.errors.length()", is(2)))
        .andExpect(jsonPath("$.errors[0]", is("Row 3 ignored")))
        .andExpect(jsonPath("$.errors[1]", is("Row 5 ignored")));
  }
}
