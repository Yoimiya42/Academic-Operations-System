package uk.ac.ucl.comp0010.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import uk.ac.ucl.comp0010.model.Registration;

/**
 * Spring Data JPA repository for the {@link Registration} entity.
 *
 * @author Waiwai
 */
@RepositoryRestResource(collectionResourceRel = "registrations", path = "registrations")
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

}
