package uk.ac.ucl.comp0010.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object representing a module returned to the client.
 * This DTO is used in API responses and contains a flattened view of
 * the {@link Module} entity, avoiding direct exposure of JPA entities.
 *
 * @author Fangming Luan
 */
@Getter
@AllArgsConstructor
public class ModuleResponseDto {
  private String code;
  private String name;
}




