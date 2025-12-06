package uk.ac.ucl.comp0010.repository;

import java.util.List;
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
  /**
   * Find a specific registration for a student in a particular module.
   *
   * @param studentId student's id
   * @param moduleCode module's code
   */
  Optional<Registration> findByStudentIdAndModuleCode(
      @Param("studentId") Long studentId,
      @Param("moduleCode") String moduleCode);

  /**
   * Find all registrations for a given student.
   *
   * @param studentId student's id
   */
  List<Registration> findAllByStudentId(@Param("studentId") Long studentId);

  /**
   * Find all registrations for a given module.
   *
   * @param moduleCode module's code
   */
  List<Registration> findAllByModuleCode(@Param("moduleCode") String moduleCode);

  /**
   * Check if a student is already registered for a specific module.
   *
   * @param studentId student's id
   * @param moduleCode module's code
   */
  boolean existsByStudentIdAndModuleCode(
      @Param("studentId") Long studentId,
      @Param("moduleCode") String moduleCode);
}
