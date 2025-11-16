package uk.ac.ucl.comp0010.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import uk.ac.ucl.comp0010.model.Module;

/**
 * Spring Data JPA repository for the {@link Module} entity.
 *
 * @author Tianyi
 */
@RepositoryRestResource(collectionResourceRel = "modules", path = "modules")
public interface ModuleRepository extends JpaRepository<Module, String> {
}
