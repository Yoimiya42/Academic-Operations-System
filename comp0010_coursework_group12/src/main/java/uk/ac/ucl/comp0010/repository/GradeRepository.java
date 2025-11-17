package uk.ac.ucl.comp0010.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.ucl.comp0010.model.Grade;

/**
 * Repository for {@link Grade} entity.
 *
 * @author Fangming Luan
 */

public interface GradeRepository extends JpaRepository<Grade, Long> {

}
