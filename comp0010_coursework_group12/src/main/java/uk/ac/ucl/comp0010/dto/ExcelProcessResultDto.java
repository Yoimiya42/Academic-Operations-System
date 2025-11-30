package uk.ac.ucl.comp0010.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Data transfer object for excel process results
 * including counts of success and errors
 * with the error messages.
 *
 * @author WaiWai
 */
public class ExcelProcessResultDto {

  private int successCount;
  private int errorCount;
  private List<String> errors;

  /**
   * The dto for excel process results row by row.
   *
   * @param successCount the count for successs rows
   * @param errors the list of errors on rows
   */
  public ExcelProcessResultDto(int successCount, List<String> errors) {
    this.successCount = successCount;
    this.errors = errors;
    this.errorCount = errors.size();
  }

  public int getSuccessCount() {
    return successCount;
  }

  public int getErrorCount() {
    return errorCount;
  }

  public List<String> getErrors() {
    return errors;
  }
}
