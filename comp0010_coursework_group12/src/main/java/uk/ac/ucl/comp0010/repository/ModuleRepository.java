package uk.ac.ucl.comp0010.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.ucl.comp0010.model.Module;

/**
 * Spring Data JPA repository for the {@link Module} entity.
 *
 * @author Tianyi
 */
public interface ModuleRepository extends JpaRepository<Module, String> {

}
