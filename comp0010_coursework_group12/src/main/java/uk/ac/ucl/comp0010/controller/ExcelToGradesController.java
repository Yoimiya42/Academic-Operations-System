package uk.ac.ucl.comp0010.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import uk.ac.ucl.comp0010.dto.ExcelProcessResultDto;
import uk.ac.ucl.comp0010.service.ExcelToGradesService;


/**
 * REST controller for providing an Excel template for module gradebooks
 * and a upload and process Excel function.
 *
 * @author WaiWai
 */
@RestController
@RequestMapping("/excel-to-grades")
public class ExcelToGradesController {

  private final ExcelToGradesService excelToGradesService;

  /**
   * Creates a new {@code ExcelToGradesController}.
   *
   * @param excelToGradesService the service used for Excel to grades operations
   */
  public ExcelToGradesController(final ExcelToGradesService excelToGradesService) {
    this.excelToGradesService = excelToGradesService;
  }

  /**
   * Returns the template Excel file for module gradebooks.
   *
   * @return HTTP 200 with the Excel file as an attachment
   * @throws IOException if the template file cannot be read
   */
  @GetMapping("/excel-template")
  public ResponseEntity<InputStreamResource> downloadExcelTemplate() throws IOException {
    // Load file from classpath
    ClassPathResource templateFile = new ClassPathResource("ModuleGradebookTemplate.xlsx");

    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.CONTENT_DISPOSITION,
        "attachment; filename=ModuleGradebookTemplate.xlsx");

    return ResponseEntity
        .ok()
        .headers(headers)
        .contentLength(templateFile.contentLength())
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(new InputStreamResource(templateFile.getInputStream()));
  }

  /**
   * Gets the excel and call services to process it.
   *
   * @param file The excel file uploaded
   * @return HTTP 200
   * @throws IOException when theres error in uploading the file
   */
  @PostMapping("/upload")
  public ResponseEntity<ExcelProcessResultDto> uploadExcel(
      @RequestParam("file") MultipartFile file) throws IOException {

    if (file.isEmpty()) {
      return ResponseEntity.badRequest().body(
          new ExcelProcessResultDto(0, List.of("No file uploaded"))
      );
    }

    ExcelProcessResultDto result =
        excelToGradesService.processExcel(file.getInputStream());

    return ResponseEntity.ok(result);
  }


}
