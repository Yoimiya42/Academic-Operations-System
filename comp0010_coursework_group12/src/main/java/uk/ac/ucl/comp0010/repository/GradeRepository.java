package uk.ac.ucl.comp0010.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.ucl.comp0010.model.Grade;

/**
 * Repository for {@link Grade} entity.
 *
 * @author Fangming Luan
 */

public interface GradeRepository extends JpaRepository<Grade, Long> {

  Optional<Grade> findByStudentIdAndModuleCode(Long studentId, String moduleCode);

  List<Grade> findAllByStudentId(Long studentId);

  List<Grade> findAllByModuleCode(String moduleCode);

  boolean existsByStudentIdAndModuleCode(Long studentId, String moduleCode);
}
