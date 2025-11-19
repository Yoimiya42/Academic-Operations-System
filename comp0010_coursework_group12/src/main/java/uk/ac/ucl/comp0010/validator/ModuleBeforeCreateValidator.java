package uk.ac.ucl.comp0010.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.core.annotation.HandleBeforeCreate;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.stereotype.Component;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.repository.ModuleRepository;

/**
 * This is a Spring Data REST event handler.
 * It is automatically invoked when SDR events occur (e.g., "BeforeCreate").
 */
@Component
@RepositoryEventHandler(Module.class)
public class ModuleBeforeCreateValidator {
  @Autowired
  private ModuleRepository moduleRepository;

  /**
   * This method is called *Before* a Module entity is *Created*.
   *
   * @param module the module object about to be created via POST/modules
   */
  @HandleBeforeCreate
  public void handleModuleBeforeCreate(Module module) {
    if (module.getCode() == null || module.getCode().trim().isEmpty()) {
      throw new IllegalArgumentException("Module code is required and cannot be null or empty.");
    }

    if (moduleRepository.existsById(module.getCode())) {
      throw new IllegalArgumentException("Module code " + module.getCode() + " already exists.");
    }
  }

}
