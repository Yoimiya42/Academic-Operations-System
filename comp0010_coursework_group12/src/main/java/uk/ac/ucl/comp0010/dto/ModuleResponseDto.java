package uk.ac.ucl.comp0010.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Data Transfer Object representing a module returned to the client.
 * This DTO is used in API responses and contains a flattened view of
 * the {@link Module} entity, avoiding direct exposure of JPA entities.
 *
 * @author Fangming Luan
 */
@Data
@AllArgsConstructor
public class ModuleResponseDto {
  private String code;
  private String name;
}




