package uk.ac.ucl.comp0010.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import uk.ac.ucl.comp0010.model.Module;

/**
 * Spring Data JPA repository for the {@link Module} entity.
 *
 * @author Tianyi
 */
@RepositoryRestResource(collectionResourceRel = "modules", path = "modules")
public interface ModuleRepository extends JpaRepository<Module, String> {
  /**
   * Finds a module by their ModuleCode.
   ** Fix: add {@link Param} to ensure Swagger can scan such api endpoint.
   *
   * @param code the code for the module
   * @return an {@link Optional} containing the {@link Module} if found,
   *         or an empty {@link Optional} otherwise
   */
  Optional<Module> findByCode(@Param("code")String code);

  List<Module> findByTeacherUsername(String username);

}
