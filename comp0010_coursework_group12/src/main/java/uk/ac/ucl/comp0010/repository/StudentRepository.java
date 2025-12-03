package uk.ac.ucl.comp0010.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import uk.ac.ucl.comp0010.model.Student;

/**
 * Spring Data JPA repository for the {@link Student} entity.
 *
 * @author Tianyi
 */
@RepositoryRestResource(collectionResourceRel = "students", path = "students")
public interface StudentRepository extends JpaRepository<Student, Long> {
  /**
   * Finds a student by their ID, eagerly fetching the grade collection.
   *
   * @param id the ID of the student to find.
   * @return an {@link Optional} describing the found student, or an empty {@link Optional}.
   */
  @Query("SELECT s FROM Student s LEFT JOIN FETCH s.grades WHERE s.id = :id")
  Optional<Student> findByIdWithGrades(@Param("id") Long id);

  /**
   * Finds a student by their ID, eagerly fetching the registration collection.
   *
   * @param id the ID of the student to find.
   * @return an {@link Optional} describing the found student, or an empty {@link Optional}.
   */
  @Query("SELECT s FROM Student s LEFT JOIN FETCH s.registrations WHERE s.id = :id")
  Optional<Student> findByIdWithRegistrations(@Param("id") Long id);

  /**
   * Finds a student by their username.
   * Spring Data JPA automatically generates the query based on the method name.
   *
   * @param userName the username to search for
   * @return an {@link Optional} containing the {@link Student} if found,
   *         or an empty {@link Optional} otherwise
   */
  Optional<Student> findByUserName(@Param("userName") String userName);
}